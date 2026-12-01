package com.statusmaxing;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/**
 * Main graphical application for StatusMaxing.
 */
public class App extends Application {

    private final TextField name = new TextField("Player");
    private final TextField age = new TextField("24");
    private final TextField height = new TextField("70");
    private final TextField weight = new TextField("170");
    private final TextField income = new TextField("3800");
    private final TextField savings = new TextField("16500");
    private final TextField debt = new TextField("2000");

    private final TextField housePrice = new TextField("400000");
    private final TextField houseRate = new TextField("6.5");
    private final TextField carPrice = new TextField("30000");
    private final TextField carRate = new TextField("7");
    private final TextField weddingBudget = new TextField("34200");
    private final TextField childBudget = new TextField("29325");

    private final ProgressBar statusBar = new ProgressBar();

    private final Label scoreLabel = new Label();
    private final Label rankLabel = new Label();
    private final Label statsLabel = new Label();
    private final Label message = new Label();

    private final VBox quests = new VBox(12);

    private final ScoreCalculator scores = new ScoreCalculator();
    private final LoanCalculator loans = new LoanCalculator();
    private final LifeGoalCalculator life = new LifeGoalCalculator();
    private final HealthGoalCalculator health = new HealthGoalCalculator();

    /**
     * Creates the main player dashboard.
     *
     * @param stage primary application stage
     */
    @Override
    public void start(Stage stage) {

        Label title = new Label("STATUSMAXING");
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: bold;");

        Label subtitle = new Label("PLAYER STATUS // V1.0");

        VBox profile = panel("PLAYER PROFILE");

        profile.getChildren().addAll(
                field("Name", name),
                field("Age", age),
                field("Height (inches)", height),
                field("Weight (lbs)", weight),
                field("Monthly income ($)", income),
                field("Savings ($)", savings),
                field("Total debt ($)", debt)
        );

        Button recalculate = new Button("RECALCULATE");
        recalculate.setMaxWidth(Double.MAX_VALUE);
        recalculate.setOnAction(event -> updateDashboard());

        Button simulate = new Button("SIMULATE FUTURE");
        simulate.setMaxWidth(Double.MAX_VALUE);
        simulate.setOnAction(event -> simulateFuture());

        profile.getChildren().addAll(recalculate, simulate);

        VBox status = panel("PLAYER STATUS");

        scoreLabel.setStyle(
                "-fx-font-size: 42px; -fx-text-fill: #efc65a;");

        rankLabel.setStyle(
                "-fx-font-size: 22px; -fx-text-fill: #efc65a;");

        statsLabel.setStyle("-fx-font-size: 16px;");
        statsLabel.setWrapText(true);

        PlayerAvatar avatar = new PlayerAvatar();

        statusBar.setMaxWidth(Double.MAX_VALUE);
        statusBar.getStyleClass().add("status-bar");

        VBox character = new VBox(8, avatar, rankLabel);
        character.setAlignment(Pos.CENTER);

        status.getChildren().addAll(
                character, scoreLabel, statusBar, statsLabel);

        HBox top = new HBox(20, profile, status);
        HBox.setHgrow(profile, Priority.ALWAYS);
        HBox.setHgrow(status, Priority.ALWAYS);

        profile.setMaxWidth(Double.MAX_VALUE);
        status.setMaxWidth(Double.MAX_VALUE);

        VBox questPanel = panel("LIFE QUESTS");
        questPanel.getChildren().add(quests);

        VBox settings = panel("QUEST SETTINGS");

        settings.getChildren().addAll(
                field("House price ($)", housePrice),
                field("Mortgage rate (%)", houseRate),
                field("Car price ($)", carPrice),
                field("Car loan rate (%)", carRate),
                field("Wedding budget ($)", weddingBudget),
                field("Annual child cost ($)", childBudget)
        );

        Button updateGoals = new Button("UPDATE QUESTS");
        updateGoals.setMaxWidth(Double.MAX_VALUE);
        updateGoals.setOnAction(event -> updateDashboard());
        settings.getChildren().add(updateGoals);

        Label disclaimer = new Label(
                "Game scores only. Financial quests use savings independently. "
                + "Loan payments exclude taxes, insurance and fees. "
                + "BMI is not a complete health assessment.");

        disclaimer.setWrapText(true);
        disclaimer.setStyle("-fx-text-fill: #91a99a; -fx-font-size: 11px;");

        VBox root = new VBox(18,
                title, subtitle, top, questPanel, settings, message, disclaimer);

        root.setPadding(new Insets(25));

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);

        Scene scene = new Scene(scroll, 1100, 850);

        scene.getStylesheets().add(
                getClass().getResource("/statusmaxing.css")
                        .toExternalForm());

        stage.setTitle("StatusMaxing - Life RPG");
        stage.setMinWidth(800);
        stage.setMinHeight(600);
        stage.setScene(scene);

        updateDashboard();

        stage.show();
    }


    private void simulateFuture() {
        try {
            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("StatusMaxing - Future Simulator");
            dialog.setHeaderText("PROJECT YOUR NEXT LEVEL");

            TextField months = new TextField("12");
            TextField contribution = new TextField("1000");

            VBox inputs = new VBox(12,
                    field("Months", months),
                    field("Monthly savings ($)", contribution));

            inputs.setPadding(new Insets(15));

            dialog.getDialogPane().setContent(inputs);
            dialog.getDialogPane().getButtonTypes().addAll(
                    ButtonType.OK, ButtonType.CANCEL);

            if (dialog.showAndWait().orElse(ButtonType.CANCEL)
                    != ButtonType.OK) {
                return;
            }

            int timeline = Integer.parseInt(months.getText());

            if (timeline <= 0) {
                throw new IllegalArgumentException(
                        "Timeline must be positive.");
            }

            double monthlyContribution = number(contribution);

            double currentSavings = number(savings);
            double projectedSavings =
                    currentSavings + monthlyContribution * timeline;

            if (!Double.isFinite(projectedSavings)) {
                throw new IllegalArgumentException(
                        "Projected savings are too large.");
            }

            User user = new User(
                    name.getText(),
                    Integer.parseInt(age.getText()),
                    "Male",
                    number(weight),
                    number(height));

            health.calculateHealthScore(user);

            FinancialProfile current = new FinancialProfile(
                    number(income), currentSavings, number(debt));

            FinancialProfile projected = new FinancialProfile(
                    number(income), projectedSavings, number(debt));

            double houseTarget = loans.calculateDownPayment(
                    number(housePrice), 20);

            double carTarget = loans.calculateDownPayment(
                    number(carPrice), 20);

            String result = String.format(
                    "TIMELINE: %d months%n%n" +
                    "CURRENT SAVINGS: $%,.2f%n" +
                    "PROJECTED SAVINGS: $%,.2f%n%n" +
                    "CURRENT SCORE: %d / 1000%n" +
                    "PROJECTED SCORE: %d / 1000%n" +
                    "PROJECTED RANK: %s%n%n" +
                    "HOUSE QUEST: %.1f%%%n" +
                    "CAR QUEST: %.1f%%%n" +
                    "MARRIAGE QUEST: %.1f%%%n" +
                    "CHILD QUEST: %.1f%%%n%n" +
                    "Original profile unchanged.",
                    timeline,
                    currentSavings,
                    projectedSavings,
                    scores.computeStatusScore(user, current),
                    scores.computeStatusScore(user, projected),
                    projected.evaluateFinancialStanding(),
                    loans.calculateSavingsProgress(
                            projectedSavings, houseTarget),
                    loans.calculateSavingsProgress(
                            projectedSavings, carTarget),
                    life.calculateWeddingReadiness(
                            projectedSavings, number(weddingBudget)),
                    life.calculateChildReadiness(
                            projectedSavings, number(childBudget)));

            Alert output = new Alert(Alert.AlertType.INFORMATION);
            output.setTitle("Simulation Results");
            output.setHeaderText("FUTURE STATUS");
            output.setContentText(result);
            output.getDialogPane().setMinWidth(480);
            output.showAndWait();

        } catch (IllegalArgumentException exception) {
            message.setText(
                    "SIMULATION ERROR: " + exception.getMessage());
        }
    }

    private void updateDashboard() {
        try {
            int playerAge = Integer.parseInt(age.getText());

            double playerHeight = number(height);
            double playerWeight = number(weight);

            if (playerAge < 20 || playerHeight <= 0
                    || playerWeight <= 0) {
                throw new IllegalArgumentException(
                        "Enter a valid adult profile (age 20+).");
            }

            User user = new User(
                    name.getText(),
                    playerAge,
                    "Male",
                    playerWeight,
                    playerHeight);

            FinancialProfile finances = new FinancialProfile(
                    number(income),
                    number(savings),
                    number(debt));

            double saved = finances.getSavings();
            double bmi = user.calculateBMI();

            scoreLabel.setText(
                    scores.computeStatusScore(user, finances)
                            + " / 1000");

            statusBar.setProgress(
                    scores.computeStatusScore(user, finances) / 1000.0);

            rankLabel.setText(
                    finances.evaluateFinancialStanding());

            statsLabel.setText(String.format(
                    "PLAYER: %s%n" +
                    "AGE: %d%n" +
                    "HEIGHT: %.1f in%n" +
                    "WEIGHT: %.1f lbs%n%n" +
                    "BMI: %.2f%n%n" +
                    "NET WORTH: $%,.2f%n%n" +
                    "SAVINGS: $%,.2f%n%n" +
                    "DEBT: $%,.2f%n%n" +
                    "INCOME: $%,.2f / month",
                    user.getName(),
                    playerAge,
                    playerHeight,
                    playerWeight,
                    bmi,
                    finances.calculateNetWorth(),
                    saved,
                    finances.getTotalDebt(),
                    finances.getMonthlyIncome()));

            quests.getChildren().clear();

            double houseDown = loans.calculateDownPayment(
                    number(housePrice), 20);

            double housePayment = loans.calculateMonthlyPayment(
                    loans.calculateLoanAmount(number(housePrice), 20), number(houseRate), 360);

            addQuest("PURCHASE A HOUSE",
                    loans.calculateSavingsProgress(saved, houseDown),
                    String.format(
                            "Down payment: $%,.0f | Loan: $%,.2f/mo",
                            houseDown, housePayment));

            double carDown = loans.calculateDownPayment(
                    number(carPrice), 20);

            double carPayment = loans.calculateMonthlyPayment(
                    loans.calculateLoanAmount(number(carPrice), 20), number(carRate), 60);

            addQuest("PURCHASE A CAR",
                    loans.calculateSavingsProgress(saved, carDown),
                    String.format(
                            "Down payment: $%,.0f | Loan: $%,.2f/mo",
                            carDown, carPayment));

            addQuest("MARRIAGE",
                    life.calculateWeddingReadiness(saved, number(weddingBudget)),
                    String.format("Wedding budget: $%,.0f", number(weddingBudget)));

            addQuest("RAISE A CHILD",
                    life.calculateChildReadiness(saved, number(childBudget)),
                    String.format("Annual child budget: $%,.0f", number(childBudget)));

            addQuest("BMI REFERENCE GOAL",
                    health.calculateHealthScore(user),
                    String.format(
                            "BMI: %.2f | Reference: 18.5 - 24.9 | Weight range: %.1f - %.1f lbs",
                            bmi,
                            health.calculateMinimumHealthyWeight(playerHeight),
                            health.calculateMaximumHealthyWeight(playerHeight)));

            message.setText(
                    "SYSTEM ONLINE // QUESTS UPDATED");

        } catch (IllegalArgumentException exception) {
            message.setText(
                    "INPUT ERROR: " + exception.getMessage());
        }
    }

    private void addQuest(String title,
                          double progress,
                          String description) {

        Label heading = new Label(title);
        Label percentage = new Label(
                String.format("%.1f%%", progress));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(10,
                heading, spacer, percentage);

        ProgressBar bar = new ProgressBar(progress / 100.0);
        bar.setMaxWidth(Double.MAX_VALUE);

        Label details = new Label(description);
        details.setStyle("-fx-text-fill: #91a99a;");
        details.setWrapText(true);

        quests.getChildren().add(
                new VBox(5, header, bar, details));
    }

    private VBox panel(String title) {
        Label heading = new Label(title);
        heading.setStyle(
                "-fx-font-size: 18px; -fx-font-weight: bold;");

        VBox box = new VBox(12, heading);
        box.getStyleClass().add("panel");
        return box;
    }

    private HBox field(String title, TextField input) {
        Label label = new Label(title);
        label.setMinWidth(160);

        HBox row = new HBox(10, label, input);
        row.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(input, Priority.ALWAYS);
        return row;
    }

    private double number(TextField field) {
        double value = Double.parseDouble(field.getText());

        if (!Double.isFinite(value) || value < 0) {
            throw new IllegalArgumentException(
                    "Enter finite, non-negative numbers.");
        }

        return value;
    }

    /**
     * Launches the application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}
