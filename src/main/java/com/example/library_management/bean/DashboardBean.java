package com.example.library_management.bean;

import com.example.library_management.dao.TransactionDAO;
import com.example.library_management.model.Transaction;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import org.primefaces.model.charts.ChartData;
import org.primefaces.model.charts.bar.BarChartDataSet;
import org.primefaces.model.charts.bar.BarChartModel;
import org.primefaces.model.charts.bar.BarChartOptions;
import org.primefaces.model.charts.optionconfig.title.Title;

// --- CORRECTED IMPORTS ---
// import org.primefaces.model.charts.axes.Scales; // LINE 15: THIS WAS WRONG. REMOVED.
import org.primefaces.model.charts.axes.cartesian.CartesianScales;
import org.primefaces.model.charts.axes.cartesian.linear.CartesianLinearAxes;
import org.primefaces.model.charts.axes.cartesian.linear.CartesianLinearTicks;
// --- END ---

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Named
@ViewScoped
public class DashboardBean implements Serializable {

    private TransactionDAO transactionDAO;

    // Statistics
    private long issuedToday;
    private long issuedThisWeek;
    private long issuedThisMonth;
    private long returnedToday;
    private long returnedThisWeek;
    private long returnedThisMonth;
    private long totalOverdue;

    // Charts
    private BarChartModel memberChart;
    private BarChartModel timelinessChart;

    // Lists for Tables
    private List<Transaction> issuedBooks;
    private List<Transaction> overdueBooks;


    @PostConstruct
    public void init() {
        transactionDAO = new TransactionDAO();
        LocalDate today = LocalDate.now();

        // 1. Load Statistics
        issuedToday = transactionDAO.countIssuedByDateRange(today, today);
        issuedThisWeek = transactionDAO.countIssuedByDateRange(today.minusDays(7), today);
        issuedThisMonth = transactionDAO.countIssuedByDateRange(today.minusMonths(1), today);
        
        returnedToday = transactionDAO.countReturnedByDateRange(today, today);
        returnedThisWeek = transactionDAO.countReturnedByDateRange(today.minusDays(7), today);
        returnedThisMonth = transactionDAO.countReturnedByDateRange(today.minusMonths(1), today);
        
        totalOverdue = transactionDAO.countOverdue();

        // 2. Load Lists for Tables
        issuedBooks = transactionDAO.findActive();
        overdueBooks = transactionDAO.findOverdue();

        // 3. Create Charts
        createMemberChart();
        createTimelinessChart();
    }

    private void createMemberChart() {
        memberChart = new BarChartModel();
        ChartData data = new ChartData();

        BarChartDataSet dataSet = new BarChartDataSet();
        dataSet.setLabel("Total Books Borrowed");
        dataSet.setBackgroundColor("rgba(54, 162, 235, 0.6)");
        dataSet.setBorderColor("rgb(54, 162, 235)");
        dataSet.setBorderWidth(1);

        List<Object[]> memberData = transactionDAO.getMemberBorrowCounts();
        List<String> labels = new ArrayList<>();
        List<Object> values = new ArrayList<>();

        for (Object[] row : memberData) {
            labels.add((String) row[0]);
            values.add(((Number) row[1]).longValue());
        }

        dataSet.setData(values);
        data.addChartDataSet(dataSet);
        data.setLabels(labels);

        memberChart.setData(data);

        // Options
        BarChartOptions options = new BarChartOptions();
        Title title = new Title();
        title.setDisplay(true);
        title.setText("Member Leaderboard (Total Borrows)");
        options.setTitle(title);

        // --- CORRECTED Y-AXIS LOGIC ---
        CartesianLinearTicks ticks = new CartesianLinearTicks();
        ticks.setStepSize(1); // This forces integer steps

        CartesianLinearAxes yAxes = new CartesianLinearAxes();
        yAxes.setBeginAtZero(true);
        yAxes.setTicks(ticks);

        CartesianScales cScales = new CartesianScales();
        cScales.addYAxesData(yAxes);
        
        // Scales scales = new Scales(); // LINE 117: THIS WAS WRONG. REMOVED.
        // scales.setCartesianScales(cScales); // This logic was wrong.
        options.setScales(cScales); // LINE 119: CORRECTED. Set cScales directly.
        // --- End of Y-Axis Fix ---

        memberChart.setOptions(options);
    }

    private void createTimelinessChart() {
        timelinessChart = new BarChartModel();
        ChartData data = new ChartData();

        BarChartDataSet dataSet = new BarChartDataSet();
        dataSet.setLabel("Total Returns");

        long onTime = transactionDAO.countOnTimeReturns();
        long late = transactionDAO.countLateReturns();

        dataSet.setData(Arrays.asList(onTime, late));
        dataSet.setBackgroundColor(Arrays.asList("rgba(75, 192, 192, 0.6)", "rgba(255, 99, 132, 0.6)"));
        data.addChartDataSet(dataSet);
        data.setLabels(Arrays.asList("On-Time Returns", "Late Returns"));

        timelinessChart.setData(data);

        // Options
        BarChartOptions options = new BarChartOptions();
        Title title = new Title();
        title.setDisplay(true);
        title.setText("Return Timeliness (On-Time vs. Late)");
        options.setTitle(title);

        // --- CORRECTED Y-AXIS LOGIC ---
        CartesianLinearTicks ticks = new CartesianLinearTicks();
        ticks.setStepSize(1); // This forces integer steps

        CartesianLinearAxes yAxes = new CartesianLinearAxes();
        yAxes.setBeginAtZero(true);
        yAxes.setTicks(ticks);

        CartesianScales cScales = new CartesianScales();
        cScales.addYAxesData(yAxes);
        
        // Scales scales = new Scales(); // LINE 160: THIS WAS WRONG. REMOVED.
        // scales.setCartesianScales(cScales); // This logic was wrong.
        options.setScales(cScales); // LINE 162: CORRECTED. Set cScales directly.
        // --- End of Y-Axis Fix ---

        timelinessChart.setOptions(options);
    }

    // --- Getters ---
    public long getIssuedToday() { return issuedToday; }
    public long getIssuedThisWeek() { return issuedThisWeek; }
    public long getIssuedThisMonth() { return issuedThisMonth; }
    public long getReturnedToday() { return returnedToday; }
    public long getReturnedThisWeek() { return returnedThisWeek; }
    public long getReturnedThisMonth() { return returnedThisMonth; }
    public long getTotalOverdue() { return totalOverdue; }
    public BarChartModel getMemberChart() { return memberChart; }
    public BarChartModel getTimelinessChart() { return timelinessChart; }
    public List<Transaction> getIssuedBooks() { return issuedBooks; }
    public List<Transaction> getOverdueBooks() { return overdueBooks; }
}