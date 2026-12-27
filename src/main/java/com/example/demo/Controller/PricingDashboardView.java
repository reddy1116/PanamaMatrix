package com.example.demo.Controller;

import com.example.demo.dto.PricingRequest;
import com.example.demo.dto.PricingResponse;
import com.example.demo.entity.OptionType;
import com.example.demo.entity.PricingMethod;
import com.example.demo.service.PricingService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Footer;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

@Route("")
@PageTitle("PanamaMatrix | Option Pricing")
public class PricingDashboardView extends VerticalLayout {

    private final PricingService  pricingService;
    private final Grid<PricingResponse> historyGrid = new Grid<>(PricingResponse.class, false);
    private final Span latestPrice = new Span("Ready to price");
    private final Div analysisSummary = new Div();
    private final Div positionBarChart = new Div();
    private final Div valuationFlow = new Div();

    public PricingDashboardView(PricingService pricingService) {
        this.pricingService = pricingService;
        setWidthFull();
        setPadding(false);
        setSpacing(false);
        getStyle().set("min-height", "100vh").set("background", "#f1f5f9").set("color", "#0f172a")
                .set("--lumo-primary-color", "#0f766e").set("--lumo-primary-color-50pct", "rgba(15, 118, 110, 0.5)")
                .set("--lumo-primary-color-10pct", "rgba(15, 118, 110, 0.1)")
                .set("--lumo-primary-text-color", "#0f766e").set("--lumo-body-text-color", "#0f172a")
                .set("--lumo-secondary-text-color", "#475569").set("--lumo-header-text-color", "#0f172a");

        Header header = createHeader();
        Main main = new Main();
        main.setWidthFull();
        main.getStyle().set("max-width", "1440px").set("margin", "0 auto").set("padding", "32px 24px")
                .set("box-sizing", "border-box");

        H1 dashboardTitle = new H1("Pricing dashboard");
        dashboardTitle.getStyle().set("color", "#0f172a").set("font-size", "1.8rem").set("margin", "0");
        Paragraph dashboardSubtitle = new Paragraph("Price options, review position exposure, and follow each valuation.");
        dashboardSubtitle.getStyle().set("color", "#475569").set("margin", "6px 0 22px");

        VerticalLayout ticket = createPricingTicket();
        stylePanel(ticket);

        latestPrice.getStyle().set("display", "block").set("font-size", "1.05rem").set("font-weight", "600")
                .set("color", "#0f172a").set("background", "#ecfeff").set("border-left", "4px solid #0f766e")
                .set("border-radius", "8px").set("padding", "14px 16px").set("margin", "14px 0");
        configureHistoryGrid();
        configureChartContainers();
        configureAnalysisSummary();

        H2 analysisTitle = new H2("Valuation analysis");
        analysisTitle.getStyle().set("color", "#0f172a").set("font-size", "1.1rem").set("margin", "0");
        Paragraph analysisDescription = new Paragraph(
                "A snapshot of saved quotes. Repeated valuations are counted separately.");
        analysisDescription.getStyle().set("color", "#475569").set("margin", "6px 0 14px");
        VerticalLayout analysisSection = new VerticalLayout(analysisTitle, analysisDescription, analysisSummary);
        analysisSection.setWidthFull();
        analysisSection.setSpacing(false);
        stylePanel(analysisSection);

        HorizontalLayout charts = new HorizontalLayout(
                createChartCard("Position value by trade", positionBarChart),
                createChartCard("Valuation flow", valuationFlow));
        charts.setWidthFull();
        charts.setSpacing(true);
        charts.setAlignItems(Alignment.STRETCH);
        charts.getStyle().set("display", "grid")
                .set("grid-template-columns", "repeat(auto-fit, minmax(min(100%, 340px), 1fr))")
                .set("gap", "16px");

        H2 historyTitle = new H2("Recent valuations");
        historyTitle.getStyle().set("color", "#0f172a").set("margin", "28px 0 12px");
        main.add(dashboardTitle, dashboardSubtitle, ticket, latestPrice, analysisSection, charts, historyTitle,
                historyGrid);

        Footer footer = createFooter();
        add(header, main, footer);
        refreshHistory();
    }

    private Header createHeader() {
        H2 brand = new H2("PanamaMatrix");
        brand.getStyle().set("color", "#f8fafc").set("font-size", "1.25rem").set("margin", "0");
        Paragraph description = new Paragraph("Off-heap quantitative pricing engine");
        description.getStyle().set("color", "#cbd5e1").set("margin", "4px 0 0");
        Span modelBadge = new Span("ANALYTIC · BINOMIAL · MONTE CARLO · ML EXPERIMENTAL");
        modelBadge.getStyle().set("color", "#99f6e4").set("font-size", "0.75rem").set("font-weight", "700")
                .set("letter-spacing", "0.08em").set("border", "1px solid #0f766e").set("border-radius", "999px")
                .set("padding", "8px 12px");

        HorizontalLayout content = new HorizontalLayout(new VerticalLayout(brand, description), modelBadge);
        content.setWidthFull();
        content.setAlignItems(Alignment.CENTER);
        content.setJustifyContentMode(JustifyContentMode.BETWEEN);
        content.getStyle().set("max-width", "1440px").set("margin", "0 auto").set("flex-wrap", "wrap")
                .set("gap", "12px");
        Header header = new Header(content);
        header.setWidthFull();
        header.getStyle().set("padding", "18px 24px").set("background", "#0f172a")
                .set("border-bottom", "3px solid #0f766e").set("box-sizing", "border-box");
        return header;
    }

    private Footer createFooter() {
        Footer footer = new Footer(new Span("Panama-Matrix"));
        footer.setWidthFull();
        footer.getStyle().set("padding", "18px 24px").set("color", "#64748b").set("font-size", "0.85rem")
                .set("background", "#ffffff").set("border-top", "1px solid #e2e8f0").set("text-align", "center");
        return footer;
    }

    private void configureChartContainers() {
        positionBarChart.setWidthFull();
        positionBarChart.setHeight("220px");
        positionBarChart.getStyle().set("display", "flex").set("align-items", "stretch").set("gap", "10px")
                .set("padding", "12px 4px 0").set("box-sizing", "border-box").set("overflow-x", "auto");
        valuationFlow.setWidthFull();
        valuationFlow.getStyle().set("min-height", "220px").set("display", "flex").set("align-items", "center");
    }

    private VerticalLayout createChartCard(String title, Component content) {
        H2 heading = new H2(title);
        heading.getStyle().set("color", "#0f172a").set("font-size", "1rem").set("margin", "0 0 14px");
        VerticalLayout card = new VerticalLayout(heading, content);
        card.setWidth("100%");
        card.setPadding(true);
        card.setSpacing(false);
        card.getStyle().set("flex", "1").set("min-width", "0");
        stylePanel(card);
        return card;
    }

    private void stylePanel(VerticalLayout panel) {
        panel.getStyle().set("background", "#ffffff").set("border", "1px solid #cbd5e1")
                .set("border-radius", "12px").set("padding", "20px").set("box-sizing", "border-box");
    }

    private VerticalLayout createPricingTicket() {
        TextField symbol = new TextField("Underlying symbol");
        symbol.setValue("AAPL");
        symbol.setMaxLength(20);

        ComboBox<OptionType> optionType = new ComboBox<>("Option type");
        optionType.setItems(OptionType.values());
        optionType.setValue(OptionType.CALL);

        ComboBox<PricingMethod> pricingMethod = new ComboBox<>("Pricing engine");
        pricingMethod.setItems(PricingMethod.values());
        pricingMethod.setItemLabelGenerator(method -> switch (method) {
            case ANALYTIC -> "Analytic (Black–Scholes)";
            case BINOMIAL -> "Binomial tree";
            case MONTE_CARLO -> "Monte Carlo";
            case MACHINE_LEARNING -> "ML regression (experimental)";
        });
        pricingMethod.setValue(PricingMethod.ANALYTIC);

        NumberField spot = numberField("Spot price", 210.00, 0.01);
        NumberField strike = numberField("Strike price", 215.00, 0.01);
        NumberField rate = numberField("Risk-free rate", 0.045, 0.001);
        NumberField volatility = numberField("Volatility", 0.25, 0.01);
        NumberField maturity = numberField("Maturity (years)", 1.0, 0.1);
        NumberField quantity = numberField("Contracts", 100.0, 1.0);

        Button priceButton = new Button("Calculate fair value", event -> {
            try {
                Double contractCount = quantity.getValue();
                if (contractCount == null || contractCount <= 0 || contractCount > Integer.MAX_VALUE
                        || contractCount != Math.rint(contractCount)) {
                    Notification.show("Contract count must be a positive whole number", 4000,
                            Notification.Position.MIDDLE);
                    return;
                }
                PricingResponse result = pricingService.price(new PricingRequest(
                        symbol.getValue(),
                        optionType.getValue(),
                        decimal(spot.getValue()),
                        decimal(strike.getValue()),
                        decimal(rate.getValue()),
                        decimal(volatility.getValue()),
                        decimal(maturity.getValue()),
                        contractCount.intValue(),
                        pricingMethod.getValue()
                ));
                latestPrice.setText(result.optionType() + " " + result.symbol() + " · " + result.pricingMethod()
                        + " · fair value "
                        + result.fairValue().toPlainString() + " · position " + result.positionValue().toPlainString()
                        + " · Greeks Δ " + result.delta() + " / Γ " + result.gamma()
                        + " / Vega " + result.vega() + " / Theta " + result.theta());
                refreshHistory();
            } catch (IllegalArgumentException exception) {
                Notification.show(exception.getMessage(), 4000, Notification.Position.MIDDLE);
            }
        });
        priceButton.getStyle().set("background", "#0f766e").set("color", "#ffffff").set("font-weight", "700")
                .set("border-radius", "8px").set("padding", "0 20px");

        HorizontalLayout firstRow = new HorizontalLayout(symbol, optionType, pricingMethod, spot, strike);
        HorizontalLayout secondRow = new HorizontalLayout(rate, volatility, maturity, quantity);
        firstRow.setWidthFull();
        secondRow.setWidthFull();
        firstRow.getStyle().set("flex-wrap", "wrap").set("gap", "12px");
        secondRow.getStyle().set("flex-wrap", "wrap").set("gap", "12px");
        firstRow.setFlexGrow(1, symbol, optionType, pricingMethod, spot, strike);
        secondRow.setFlexGrow(1, rate, volatility, maturity, quantity);
        return new VerticalLayout(firstRow, secondRow, priceButton);
    }

    private NumberField numberField(String label, double initialValue, double step) {
        NumberField field = new NumberField(label);
        field.setValue(initialValue);
        field.setStep(step);
        field.setStepButtonsVisible(true);
        field.setWidth("100%");
        return field;
    }

    private BigDecimal decimal(Double value) {
        return value == null ? null : BigDecimal.valueOf(value);
    }

    private void configureHistoryGrid() {
        historyGrid.addColumn(PricingResponse::pricedAt).setHeader("Priced at").setAutoWidth(true);
        historyGrid.addColumn(PricingResponse::symbol).setHeader("Symbol").setAutoWidth(true);
        historyGrid.addColumn(PricingResponse::optionType).setHeader("Type").setAutoWidth(true);
        historyGrid.addColumn(PricingResponse::pricingMethod).setHeader("Engine").setAutoWidth(true);
        historyGrid.addColumn(PricingResponse::spotPrice).setHeader("Spot").setAutoWidth(true);
        historyGrid.addColumn(PricingResponse::strikePrice).setHeader("Strike").setAutoWidth(true);
        historyGrid.addColumn(PricingResponse::fairValue).setHeader("Fair value").setAutoWidth(true);
        historyGrid.addColumn(PricingResponse::positionValue).setHeader("Position value").setAutoWidth(true);
        historyGrid.addColumn(PricingResponse::delta).setHeader("Delta").setAutoWidth(true);
        historyGrid.addColumn(PricingResponse::gamma).setHeader("Gamma").setAutoWidth(true);
        historyGrid.addColumn(PricingResponse::vega).setHeader("Vega").setAutoWidth(true);
        historyGrid.addColumn(PricingResponse::theta).setHeader("Theta").setAutoWidth(true);
     
        historyGrid.setWidthFull();
    }

    private void refreshHistory() {
        List<PricingResponse> history = pricingService.findAll().stream()
                .sorted(Comparator.comparing(PricingResponse::pricedAt).reversed())
                .toList();
        historyGrid.setItems(history);
        updateAnalysisSummary(history);
        updatePositionBarChart(history);
        updateValuationFlow(history.isEmpty() ? null : history.getFirst());
    }

    private void configureAnalysisSummary() {
        analysisSummary.getStyle().set("display", "grid")
                .set("grid-template-columns", "repeat(auto-fit, minmax(180px, 1fr))")
                .set("gap", "12px").set("width", "100%");
    }

    private void updateAnalysisSummary(List<PricingResponse> history) {
        analysisSummary.removeAll();
        if (history.isEmpty()) {
            analysisSummary.add(emptyChartMessage("Price an option to see saved-valuation insights."));
            return;
        }

        AnalysisMetrics metrics = analyze(history);
        analysisSummary.add(
                summaryMetric("Saved valuations", Integer.toString(metrics.valuationCount()), "Quotes in history", "#0f766e"),
                summaryMetric("Combined fair-value position", metrics.aggregatePositionValue()
                        .setScale(2, RoundingMode.HALF_UP).toPlainString(), "Sum of fair value × contracts", "#4f46e5"),
                summaryMetric("Average fair value", metrics.averageFairValue()
                        .setScale(2, RoundingMode.HALF_UP).toPlainString(), "Mean value per contract", "#0f766e"),
                summaryMetric("Calls / puts", metrics.callCount() + " / " + metrics.putCount(), "By option type", "#4f46e5"));
    }

    private VerticalLayout summaryMetric(String label, String value, String detail, String accent) {
        Span title = new Span(label);
        title.getStyle().set("color", "#475569").set("font-size", "0.82rem").set("font-weight", "600");
        Span metric = new Span(value);
        metric.getStyle().set("color", accent).set("font-size", "1.35rem").set("font-weight", "700")
                .set("overflow-wrap", "anywhere");
        Span explanation = new Span(detail);
        explanation.getStyle().set("color", "#64748b").set("font-size", "0.75rem");
        VerticalLayout card = new VerticalLayout(title, metric, explanation);
        card.setPadding(true);
        card.setSpacing(false);
        card.getStyle().set("gap", "6px").set("min-width", "0").set("background", "#f8fafc")
                .set("border", "1px solid #e2e8f0").set("border-left", "3px solid " + accent)
                .set("border-radius", "8px").set("box-sizing", "border-box");
        return card;
    }

    static AnalysisMetrics analyze(List<PricingResponse> history) {
        BigDecimal aggregatePositionValue = BigDecimal.ZERO;
        BigDecimal totalFairValue = BigDecimal.ZERO;
        int callCount = 0;
        int putCount = 0;
        for (PricingResponse response : history) {
            aggregatePositionValue = aggregatePositionValue.add(response.positionValue());
            totalFairValue = totalFairValue.add(response.fairValue());
            if (response.optionType() == OptionType.CALL) {
                callCount++;
            } else {
                putCount++;
            }
        }
        BigDecimal averageFairValue = history.isEmpty() ? BigDecimal.ZERO
                : totalFairValue.divide(BigDecimal.valueOf(history.size()), 6, RoundingMode.HALF_UP);
        return new AnalysisMetrics(history.size(), aggregatePositionValue, averageFairValue, callCount, putCount);
    }

    record AnalysisMetrics(int valuationCount, BigDecimal aggregatePositionValue, BigDecimal averageFairValue,
                           int callCount, int putCount) {
    }

    private void updatePositionBarChart(List<PricingResponse> history) {
        positionBarChart.removeAll();
        if (history.isEmpty()) {
            positionBarChart.add(emptyChartMessage("Price an option to see position values."));
            return;
        }

        List<PricingResponse> recent = history.stream().limit(6).toList();
        BigDecimal maximum = recent.stream().map(PricingResponse::positionValue).max(BigDecimal::compareTo)
                .orElse(BigDecimal.ONE);
        if (maximum.signum() == 0) {
            maximum = BigDecimal.ONE;
        }
        for (PricingResponse response : recent.reversed()) {
            double percent = response.positionValue().divide(maximum, 4, RoundingMode.HALF_UP).doubleValue() * 100;
            Div bar = new Div();
            bar.setWidthFull();
            bar.getStyle().set("height", Math.max(6, percent) + "%").set("min-height", "6px")
                    .set("background", response.optionType() == OptionType.CALL ? "#0f766e" : "#4f46e5")
                    .set("border-radius", "6px 6px 2px 2px");
            bar.setTitle(response.symbol() + " " + response.optionType() + " · position "
                    + response.positionValue().toPlainString());

            Span symbol = new Span(response.symbol());
            symbol.getStyle().set("color", "#475569").set("font-size", "0.7rem")
                    .set("overflow", "hidden").set("text-overflow", "ellipsis").set("max-width", "70px");
            Div barTrack = new Div(bar);
            barTrack.setWidthFull();
            barTrack.setHeight("170px");
            barTrack.getStyle().set("display", "flex").set("align-items", "flex-end");
            VerticalLayout column = new VerticalLayout(barTrack, symbol);
            column.setWidth("100%");
            column.setPadding(false);
            column.setSpacing(true);
            column.setAlignItems(Alignment.CENTER);
            column.getStyle().set("min-width", "52px");
            positionBarChart.add(column);
        }
    }

    private void updateValuationFlow(PricingResponse response) {
        valuationFlow.removeAll();
        if (response == null) {
            valuationFlow.add(emptyChartMessage("A valuation flow will appear after your first calculation."));
            return;
        }
        HorizontalLayout flow = new HorizontalLayout(
                flowNode("SPOT", response.spotPrice().toPlainString()),
                flowArrow(),
                flowNode("STRIKE", response.strikePrice().toPlainString()),
                flowArrow(),
                flowNode("FAIR VALUE", response.fairValue().toPlainString()),
                flowArrow(),
                flowNode("POSITION × " + response.quantity(), response.positionValue().toPlainString()));
        flow.setWidthFull();
        flow.setAlignItems(Alignment.CENTER);
        flow.setJustifyContentMode(JustifyContentMode.CENTER);
        flow.getStyle().set("flex-wrap", "wrap").set("gap", "8px");
        valuationFlow.add(flow);
    }

    private VerticalLayout flowNode(String label, String value) {
        Span name = new Span(label);
        name.getStyle().set("color", "#475569").set("font-size", "0.68rem").set("font-weight", "700");
        Span amount = new Span(value);
        amount.getStyle().set("color", "#0f172a").set("font-weight", "700").set("font-size", "0.95rem");
        VerticalLayout node = new VerticalLayout(name, amount);
        node.setPadding(true);
        node.setSpacing(true);
        node.setAlignItems(Alignment.CENTER);
        node.getStyle().set("background", "#f8fafc").set("border", "1px solid #cbd5e1")
                .set("border-radius", "8px").set("min-width", "110px");
        return node;
    }

    private Span flowArrow() {
        Span arrow = new Span("→");
        arrow.getStyle().set("color", "#0f766e").set("font-size", "1.3rem").set("font-weight", "700");
        return arrow;
    }

    private Paragraph emptyChartMessage(String text) {
        Paragraph message = new Paragraph(text);
        message.getStyle().set("color", "#64748b").set("margin", "auto");
        return message;
    }
}