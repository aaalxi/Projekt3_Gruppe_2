package com.example.projekt3_gruppe_2.service;

import com.example.projekt3_gruppe_2.model.Car;
import com.example.projekt3_gruppe_2.model.CarStatus;
import com.example.projekt3_gruppe_2.model.ConditionReport;
import com.example.projekt3_gruppe_2.model.LeasingAgreement;
import com.example.projekt3_gruppe_2.model.User;
import com.example.projekt3_gruppe_2.repository.CarRepository;
import com.example.projekt3_gruppe_2.repository.ConditionReportRepository;
import com.example.projekt3_gruppe_2.repository.LeasingAgreementRepository;
import com.example.projekt3_gruppe_2.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ConditionReportService {

    private final ConditionReportRepository conditionReportRepository;
    private final LeasingAgreementRepository leasingAgreementRepository;
    private final CarRepository carRepository;
    private final HttpSession session;
    private final UserRepository userRepository;

    public ConditionReportService(ConditionReportRepository conditionReportRepository,
                                  CarRepository carRepository,
                                  LeasingAgreementRepository leasingAgreementRepository,
                                  HttpSession session, UserRepository userRepository) {
        this.conditionReportRepository = conditionReportRepository;
        this.carRepository = carRepository;
        this.leasingAgreementRepository = leasingAgreementRepository;
        this.session = session;
        this.userRepository = userRepository;
    }

    // Jesper - Beregner overkørte kilometer, gemmer rapporten og skifter bilens status til SELLABLE.
    public int saveReport(ConditionReport report) {
        if (report == null) {
            throw new IllegalArgumentException("Condition report is required");
        }
        if (report.getDamages() == null) {
            throw new IllegalArgumentException("Condition report damages are required");
        }
        if (report.getCarNumber() <= 0 || report.getKilometersDriven() < 0) {
            throw new IllegalArgumentException("Car number must be positive and kilometers driven cannot be negative");
        }

        Car car = carRepository.getCarByCarNumber(report.getCarNumber());
        if (car == null) {
            throw new IllegalArgumentException("Car not found");
        }
        if (car.getStatus() != CarStatus.MAINTENANCE) {
            throw new IllegalStateException("Car must be in maintenance before saving a condition report");
        }

        Object userIdAttribute = session.getAttribute("userId");
        if (!(userIdAttribute instanceof Integer userId) || userId <= 0) {
            throw new IllegalStateException("No valid user ID found in session");
        }

        LeasingAgreement agreement = leasingAgreementRepository.getByCarNumber(report.getCarNumber());

        int excessKilometers = 0;
        if (agreement != null) {
            excessKilometers = Math.max(0, report.getKilometersDriven() - agreement.getMaximumKilometers());
        }
        report.setExcessKilometers(excessKilometers);

        int reportId = conditionReportRepository.saveConditionReport(report, userId);
        int updatedCars = carRepository.transitionCarStatusByFrameNumber(
                car.getFrameNumber(), CarStatus.MAINTENANCE, CarStatus.SELLABLE);
        if (updatedCars != 1) {
            throw new IllegalStateException("Car status changed before it could be set to sellable");
        }
        return reportId;
    }

    public List<ConditionReport> getAllReports() {
        return conditionReportRepository.getAllConditionReports();
    }

    public ConditionReport getReportById(int id) {
        return conditionReportRepository.getConditionReportById(id);
    }

    public ConditionReport getReportByCarNumber(int carNumber) {
        return conditionReportRepository.getConditionReportByCarNumber(carNumber);
    }

    public User getUserByReportId(int reportId) {
        return userRepository.getUserByReportId(reportId);
    }
}