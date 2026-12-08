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
    /** Creates the StatusMaxing JavaFX application. */
    public App() {}

    private final TextField name = new TextField("Player");
    private final TextField age = new TextField("24");
    private final TextField height = new TextField("70");
    private final TextField weight = new TextField("170");
    private final TextField income = new TextField("3800");
    private final TextField savings = new TextField("16500");
    private final TextField expenses = new TextField("2500");
    private final TextField rent = new TextField("1200");
    private final TextField debt = new TextField("2000");
    private final TextField housePrice = new TextField("400000");
    private final TextField houseRate = new TextField("6.5");
    private final TextField houseDown = new TextField("20");
    private final TextField carDown = new TextField("20");
    private final TextField carPrice = new TextField("30000");
    private final TextField carRate = new TextField("7");
    private final TextField weddingBudget = new TextField("34200");
    private final TextField childBudget = new TextField("29325");
    private final ProgressBar statusBar = new ProgressBar();
    private final Label scoreLabel = new Label();
    private final Label rankLabel = new Label();
    private final Label levelNumber = new Label();
    private final Label overall = new Label();
    private double questTotal;
    private final Label statsLabel = new Label();
    private final Label message = new Label();
    private final VBox quests = new VBox(7);
    private final PlayerAvatar avatar = new PlayerAvatar();
    private final Label playerLabel = new Label();
    private final Label[] metrics = {new Label(),new Label(),new Label(),new Label()};
    private final javafx.scene.shape.Arc ring = new javafx.scene.shape.Arc(90,90,76,76,90,0);
    private javafx.animation.Timeline ringAnimation;
    private void animateRing(double progress) {
        if(ringAnimation!=null) ringAnimation.stop();
        ringAnimation=new javafx.animation.Timeline(new javafx.animation.KeyFrame(javafx.util.Duration.millis(1100),new javafx.animation.KeyValue(ring.lengthProperty(),-360*progress,javafx.animation.Interpolator.EASE_BOTH)));
        ringAnimation.play();
    }
    private final ComboBox<String> skin = new ComboBox<>();
    private Stage stage;
    private Scene scene;
    private VBox dashboard;
    private String tone() {
        return "Light".equals(skin.getValue()) ? "#e9bd97" :
               "Dark".equals(skin.getValue()) ? "#75482f" : "#b98258";
    }
    private void style(Dialog<?> dialog) {
        dialog.initOwner(stage);
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/statusmaxing.css").toExternalForm());
    }
    private VBox profileFields() {
        return new VBox(8, field("Name", name), field("Age", age),
            field("Height (inches)", height), field("Weight (lbs)", weight),
            field("Monthly income ($)", income), field("Savings ($)", savings),
            field("Total debt ($)", debt), field("Total expenses ($)", expenses), field("Housing included ($)", rent), new HBox(12, new Label("Skin tone"), skin));
    }
    private void edit(boolean settings) {
        TextField[] fields = settings ? new TextField[]{housePrice,houseRate,houseDown,carPrice,carRate,carDown,weddingBudget,childBudget}
            : new TextField[]{name,age,height,weight,income,savings,debt,expenses,rent};
        String[] previous = new String[fields.length];
        for(int i=0;i<fields.length;i++) previous[i]=fields[i].getText();
        String previousTone=skin.getValue();
        Dialog<ButtonType> dialog=new Dialog<>(); style(dialog);
        dialog.setTitle(settings ? "QUEST SETTINGS" : "EDIT PLAYER");
        VBox content=settings ? new VBox(8, field("House price ($)",housePrice),field("Mortgage rate (%)",houseRate),field("House down payment (%)",houseDown),field("Car price ($)",carPrice),field("Car loan rate (%)",carRate),field("Car down payment (%)",carDown),field("Wedding budget ($)",weddingBudget),field("Annual child cost ($)",childBudget)) : profileFields();
        if(!settings && !completed.isEmpty()) { Label note=new Label("Edit total monthly expenses including active loan payments. Other living costs can increase or decrease. Housing is included in expenses."); note.setWrapText(true); note.setMaxWidth(420); content.getChildren().add(note); }
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK,ButtonType.CANCEL);
        if(dialog.showAndWait().orElse(ButtonType.CANCEL)!=ButtonType.OK || !updateDashboard()) {
            for(int i=0;i<fields.length;i++) fields[i].setText(previous[i]);
            String errorText=message.getText(); skin.setValue(previousTone); updateDashboard();
            message.setText(errorText);
        }
        detachFields(content);
    }
    private void detachFields(VBox form) {
        for (javafx.scene.Node node : form.getChildren()) {
            if (node instanceof HBox) ((HBox) node).getChildren().clear();
        }
        form.getChildren().clear();
    }
    private String previewRank() {
        try { return AffordabilityCalculator.rank(gameScore(readUser(), budget())); } catch (IllegalArgumentException ex) { return "SIDE QUEST"; }
    }
    private void creation() {
        for(TextField f:new TextField[]{name,age,height,weight,income,savings,debt,expenses,rent}) f.clear();
        VBox form=profileFields(); form.getChildren().add(0,styled("PERSONAL DETAILS","muted")); form.getChildren().add(5,styled("FINANCIAL STATS","muted"));
        PlayerAvatar preview=new PlayerAvatar();
        preview.update("SIDE QUEST",tone());
        skin.setOnAction(e->preview.update(previewRank(),tone()));
        javafx.beans.value.ChangeListener<String> refresh=(o,a,b)->preview.update(previewRank(),tone());
        for(TextField f:new TextField[]{income,savings,debt,expenses,rent}) f.textProperty().addListener(refresh);
        Button demo=new Button("LOAD DEMO PLAYER");
        demo.setOnAction(e->{name.setText("Player 01");age.setText("24");height.setText("70");weight.setText("170");income.setText("3800");savings.setText("16500");debt.setText("2000");expenses.setText("2500");rent.setText("1200");preview.update(previewRank(),tone());});
        Label error=new Label(); error.setWrapText(true);
        Button enter=new Button("START GAME  →"); enter.getStyleClass().add("primary");
        enter.setOnAction(e->{if(updateDashboard()){skin.setOnAction(null);for(TextField f:new TextField[]{income,savings,debt,expenses,rent}) f.textProperty().removeListener(refresh);detachFields(form);scene.setRoot(dashboard);}else error.setText(message.getText());});
        enter.setMaxWidth(Double.MAX_VALUE); demo.setMaxWidth(Double.MAX_VALUE);
        VBox left=panel("CREATE YOUR PLAYER"); left.getChildren().addAll(form,enter,demo,error); left.setMaxWidth(560);
        VBox right=panel("CHARACTER PREVIEW"); right.setAlignment(Pos.CENTER); right.getChildren().addAll(preview,styled("YOUR CHARACTER","section-title"));
        HBox columns=new HBox(22,right,left); columns.setAlignment(Pos.CENTER); HBox.setHgrow(left,Priority.ALWAYS);
        VBox root=new VBox(22,heading("STATUSMAXING"),styled("CREATE YOUR PLAYER","section-title"),columns); root.setAlignment(Pos.CENTER); root.setPadding(new Insets(28)); scene.setRoot(scroll(root));
    }

    private ScrollPane scroll(VBox root) { ScrollPane pane=new ScrollPane(root);pane.setFitToWidth(true);return pane; }
    private Label heading(String text) { Label l=new Label(text);l.getStyleClass().add("game-title");return l; }

    private final ScoreCalculator scores = new ScoreCalculator();
    private final LoanCalculator loans = new LoanCalculator();
    private final LifeGoalCalculator life = new LifeGoalCalculator();
    private final HealthGoalCalculator health = new HealthGoalCalculator();
    /**
     * Creates the main player dashboard.
     *
     * @param stage primary application stage
     */
    private Label styled(String text, String css) {
        Label l=new Label(text); l.getStyleClass().add(css); return l;
    }
    private javafx.scene.shape.SVGPath glyph(String path) {
        javafx.scene.shape.SVGPath g=new javafx.scene.shape.SVGPath();
        g.setContent(path); g.getStyleClass().add("glyph"); return g;
    }
    private static final String HOME="M2 11 L12 2 L22 11 M5 9 V22 H10 V15 H15 V22 H19 V9";
    private static final String FLAG="M3 23 V2 L10 2 L15 5 L22 3 V14 L15 16 L10 13 H3";
    private static final String BARS="M3 22 V15 H6 V22 Z M10 22 V9 H13 V22 Z M17 22 V2 H20 V22 Z";
    private static final String PERSON="M12 2 A5 5 0 1 0 12 12 A5 5 0 1 0 12 2 M3 23 V20 Q12 10 21 20 V23 Z";
    private Button action(String text,String path,Runnable run) {
        Button b=new Button(text,glyph(path)); b.setContentDisplay(ContentDisplay.TOP);
        b.setOnAction(e->run.run()); b.setMaxWidth(Double.MAX_VALUE); return b;
    }
    /**
     * Initializes and displays the JavaFX application.
     * @param stage primary JavaFX stage
     */
    @Override
    public void start(Stage stage) {
        this.stage=stage;
        java.io.InputStream font=getClass().getResourceAsStream("/retro.ttf");
        if(font!=null) javafx.scene.text.Font.loadFont(font,16);
        skin.getItems().addAll("Light","Medium","Dark"); skin.setValue("Medium");
        VBox player=new VBox(8); player.getStyleClass().addAll("panel","player-panel");
        player.setAlignment(Pos.TOP_CENTER); player.setPrefWidth(330); player.setMinWidth(320);
        playerLabel.getStyleClass().add("player-name"); playerLabel.setMaxWidth(Double.MAX_VALUE); playerLabel.setAlignment(Pos.CENTER);
        javafx.scene.shape.Circle track=new javafx.scene.shape.Circle(76,javafx.scene.paint.Color.TRANSPARENT);
        track.setStroke(javafx.scene.paint.Color.web("#263b2d")); track.setStrokeWidth(13);
        ring.setFill(javafx.scene.paint.Color.TRANSPARENT); ring.setStroke(javafx.scene.paint.Color.web("#62f67b")); ring.setStrokeWidth(13); ring.setSmooth(true); ring.setStrokeLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        track.setCenterX(90); track.setCenterY(90);
        Pane ringPane=new Pane(track,ring); ringPane.setMinSize(180,180); ringPane.setPrefSize(180,180); ringPane.setMaxSize(180,180);
        levelNumber.getStyleClass().add("level-number"); rankLabel.getStyleClass().add("rank");
        VBox level=new VBox(-3,styled("LV.","rank"),levelNumber,rankLabel); level.setAlignment(Pos.CENTER);
        StackPane dial=new StackPane(ringPane,level); dial.setMinHeight(180);
        scoreLabel.getStyleClass().add("score"); statusBar.setMaxWidth(Double.MAX_VALUE);
        Region scoreSpace=new Region(); HBox.setHgrow(scoreSpace,Priority.ALWAYS);
        HBox scoreLine=new HBox(4,new Label("STATUS SCORE"),scoreSpace,scoreLabel); scoreLine.setAlignment(Pos.CENTER_LEFT);
        VBox scoreCard=new VBox(6,scoreLine,statusBar); scoreCard.getStyleClass().add("quest-card");
        player.getChildren().addAll(avatar,playerLabel,dial,scoreCard);
        HBox metricsRow=new HBox(8); metricsRow.getStyleClass().add("panel");
        String[] names={"SAVINGS","DEBT","INCOME","NET WORTH"};
        String[] icons={"M3 7 A9 4 0 1 0 21 7 A9 4 0 1 0 3 7 M3 7 V13 Q12 21 21 13 V7 M3 13 V18 Q12 26 21 18 V13", "M2 4 H22 V20 H2 Z M2 10 H22 M5 15 H12",BARS};
        for(int i=0;i<4;i++) {
            metrics[i].getStyleClass().add(i==3?"net-worth":"metric");
            VBox tile=new VBox(5); tile.setAlignment(Pos.CENTER); tile.setMaxWidth(Double.MAX_VALUE); tile.setPrefWidth(180);
            if(i<3) tile.getChildren().add(glyph(icons[i])); else {
        tile.getStyleClass().add("net-tile");
        tile.setCursor(javafx.scene.Cursor.HAND);
        tile.setOnMouseClicked(event -> netWorthDetails());
        Tooltip.install(tile, new Tooltip(
            "Click for savings, assets, debt and expenses"));
    }
            tile.getChildren().addAll(metrics[i],styled(i==3?"NET WORTH (i)":names[i],"muted")); HBox.setHgrow(tile,Priority.ALWAYS); metricsRow.getChildren().add(tile);
        }
        Region questSpace=new Region(); HBox.setHgrow(questSpace,Priority.ALWAYS);
        overall.getStyleClass().add("overall"); HBox questHead=new HBox(10,glyph(FLAG),styled("LIFE QUESTS","section-title"),questSpace,overall); questHead.setAlignment(Pos.CENTER_LEFT);
        VBox questPanel=new VBox(12,questHead,quests); questPanel.getStyleClass().addAll("panel","quest-panel");
        quests.setSpacing(3); VBox.setVgrow(quests,Priority.ALWAYS);
        Button recalc=action("RECALCULATE","M20 8 A9 9 0 0 0 4 8 M20 2 V8 H14 M4 16 A9 9 0 0 0 20 16 M4 22 V16 H10",()->updateDashboard()); recalc.getStyleClass().add("primary");
        Button simulate=action("SIMULATE FUTURE",BARS,()->simulateFuture());
        Button edit=action("EDIT PLAYER","M3 17 L17 3 L22 8 L8 22 H3 Z M14 6 L19 11",()->edit(false));
        Button settings=action("QUEST SETTINGS","M12 2 L15 5 L20 5 L20 10 L23 12 L20 15 L20 20 L15 20 L12 23 L9 20 L4 20 L4 15 L1 12 L4 9 L4 5 L9 5 Z M12 8 A4 4 0 1 0 12 16 A4 4 0 1 0 12 8",()->edit(true));
        HBox actions=new HBox(10,recalc,simulate,edit,settings);
        for(Button button:new Button[]{edit,settings,recalc,simulate}) {button.setPrefWidth(180); HBox.setHgrow(button,Priority.ALWAYS); button.getStyleClass().add("action");}
        message.setWrapText(true); message.managedProperty().bind(message.textProperty().isNotEmpty()); message.visibleProperty().bind(message.managedProperty());
        VBox right=new VBox(12,metricsRow,cashFlow,questPanel,message,actions); HBox.setHgrow(right,Priority.ALWAYS); VBox.setVgrow(questPanel,Priority.ALWAYS);
        HBox top=new HBox(16,player,right);
        Button hub=action("Hub",HOME,()->updateDashboard()); hub.getStyleClass().add("active-nav");
        Button questNav=action("Quests",FLAG,()->completedDialog());
        Button simNav=action("Simulate",BARS,()->simulateFuture());
        Button profileNav=action("Profile",PERSON,()->edit(false));
        for(Button button:new Button[]{hub,questNav,simNav,profileNav}) {button.getStyleClass().add("nav"); button.setPrefWidth(115);}
        Region space=new Region(); HBox.setHgrow(space,Priority.ALWAYS);
        HBox header=new HBox(12,new VBox(0,heading("STATUSMAXING"),styled("LIFE PROGRESSION SYSTEM","muted")),space,hub,questNav,simNav,profileNav); header.setAlignment(Pos.CENTER_LEFT); header.getStyleClass().add("header");
        dashboard=new VBox(14,header,top); dashboard.setPadding(new Insets(16));
        scene=new Scene(new VBox(),1200,760); scene.getStylesheets().add(getClass().getResource("/statusmaxing.css").toExternalForm());
        stage.setTitle("StatusMaxing"); stage.setMinWidth(1000); stage.setMinHeight(700); stage.setScene(scene);
        creation(); stage.show();
    }

    private final Label cashFlow = styled("", "muted");
    private final AffordabilityCalculator engine = new AffordabilityCalculator();
    private final java.util.LinkedHashMap<String, AffordabilityCalculator.Goal> completed = new java.util.LinkedHashMap<>();
    private double prepaidChildMonthly;

    private final java.util.Map<String, Double> ownedAssets =
        new java.util.LinkedHashMap<>();

    private double assetValue() {
        return ownedAssets.values().stream()
            .mapToDouble(Double::doubleValue).sum();
    }

    private double purchaseValue(String title) {
        if (title.equals("HOME OWNERSHIP")) return number(housePrice);
        if (title.equals("DREAM CAR")) return number(carPrice);
        return 0;
    }

    private void netWorthDetails() {
        try {
            ExpenseProfile b = budget();
            StringBuilder text = new StringBuilder(
                String.format("Savings: $%,.2f%n", b.savings));

            ownedAssets.forEach((title,value) ->
                text.append(String.format("%s: +$%,.2f%n",
                    title,value)));

            text.append(String.format(
                "Total assets excluding savings: $%,.2f%n" +
                "Outstanding debt: $%,.2f%n%n" +
                "NET WORTH: $%,.2f%n%n" +
                "Monthly income: $%,.2f%n" +
                "Monthly expenses: $%,.2f%n" +
                "Monthly cash flow: $%,.2f%n%n" +
                "Net worth = savings + owned assets - debt.\n" +
                "Asset values remain fixed at purchase price.",
                assetValue(), b.debt,
                b.savings+assetValue()-b.debt,
                b.income,b.expenses,b.cashFlow()));

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            style(alert);
            alert.setTitle("NET WORTH");
            alert.setHeaderText("YOUR FINANCIAL BREAKDOWN");
            alert.setContentText(text.toString());
            alert.showAndWait();
        } catch (IllegalArgumentException ex) {
            message.setText(ex.getMessage());
        }
    }
    private final java.util.ArrayDeque<Decision> history = new java.util.ArrayDeque<>();
    private static class Decision {
        final String title; final ExpenseProfile before, after;
        Decision(String title, ExpenseProfile before, ExpenseProfile after) { this.title=title; this.before=before; this.after=after; }
    }
    private User readUser() {
        int a=Integer.parseInt(age.getText());
        if(a<20 || name.getText().trim().isEmpty() || number(height)<=0 || number(weight)<=0) throw new IllegalArgumentException("Enter a valid adult profile.");
        return new User(name.getText(),a,"Male",number(weight),number(height));
    }
    private ExpenseProfile budget() {
        ExpenseProfile b=new ExpenseProfile(number(income),number(expenses),Double.parseDouble(savings.getText()),number(debt),number(rent));
        double committed=0, principal=0, housing=0;
        for(AffordabilityCalculator.Goal g:completed.values()) { committed+=g.payment; principal+=g.principal; if(g.replacesHousing)housing=g.payment; }
        if(b.expenses+0.01<committed+Math.max(0,b.housing-housing) || b.debt+0.01<principal || b.housing+0.01<housing) throw new IllegalArgumentException("Totals must cover active loan payments and balances. Use Quests to pay off a loan.");
        return b;
    }
    private int gameScore(User u, ExpenseProfile b) { return engine.score(b,health.calculateHealthScore(u),assetValue()); }
    private void writeBudget(ExpenseProfile b) {
        income.setText(Double.toString(b.income)); expenses.setText(Double.toString(b.expenses)); savings.setText(Double.toString(b.savings)); debt.setText(Double.toString(b.debt)); rent.setText(Double.toString(b.housing));
    }
    private java.util.LinkedHashMap<String,AffordabilityCalculator.Goal> goals(ExpenseProfile b) {
        java.util.LinkedHashMap<String,AffordabilityCalculator.Goal> g=new java.util.LinkedHashMap<>();
        double hp=number(housePrice), cp=number(carPrice);
        double hd=number(houseDown)/100;
        double cd=number(carDown)/100;

        if(hd>1 || cd>1)
            throw new IllegalArgumentException(
                "Down payments must be between 0 and 100 percent.");

        double hl=hp*(1-hd), cl=cp*(1-cd);
        g.put("HOME OWNERSHIP",new AffordabilityCalculator.Goal(hp*(hd+.03),hl==0?0:loans.calculateMonthlyPayment(hl,number(houseRate),360),hp*.018/12,hl,number(houseRate),360,true));
        g.put("DREAM CAR",new AffordabilityCalculator.Goal(cp*cd,cl==0?0:loans.calculateMonthlyPayment(cl,number(carRate),60),350,cl,number(carRate),60,false));
        g.put("MARRIAGE",new AffordabilityCalculator.Goal(number(weddingBudget),0,0,0,0,0,false));
        g.put("START A FAMILY",new AffordabilityCalculator.Goal(number(childBudget)/4,0,number(childBudget)/12,0,0,0,false));
        g.put("HEALTH MILESTONE",new AffordabilityCalculator.Goal(0,0,0,0,0,0,false)); return g;
    }
    private void completedDialog() {
        Dialog<ButtonType> d=new Dialog<>(); style(d); d.setTitle("QUESTS");
        VBox rows=new VBox(12);
        Label feedback=new Label(); feedback.setWrapText(true);
        Runnable refresh=()->{
            rows.getChildren().clear();
            if(completed.isEmpty()) rows.getChildren().add(new Label("No completed quests yet."));
            completed.forEach((title,g)->{
                boolean child=title.equals("START A FAMILY");
                String detail=g.principal>0?String.format("Loan balance: $%,.2f",g.principal):
                    child?(prepaidChildMonthly>0?"One year prepaid":"Annual expenses ongoing"):"Completed / fully paid";
                VBox row=new VBox(5,new Label(title),new Label(detail));
                if(g.principal>0 || (child && prepaidChildMonthly==0 && g.running>0)) {
                    Button pay=new Button(g.principal>0?"PAY OFF LOAN":"PREPAY ONE YEAR");
                    pay.setOnAction(e->{
                        try { payoffGoal(title); pay.setDisable(true);
                            row.getChildren().set(1,new Label(child?"One year prepaid":"Fully paid — still owned"));
                            feedback.setText("PAYMENT SUCCESSFUL — dashboard updated.");
                        } catch(IllegalArgumentException ex){feedback.setText("PAYMENT FAILED: "+ex.getMessage());}
                    });
                    row.getChildren().add(pay);
                }
                rows.getChildren().add(row);
            });
            rows.getChildren().add(feedback);
        };
        refresh.run();
        d.getDialogPane().setContent(rows);
        ButtonType undo=new ButtonType("UNDO LAST DECISION");
        d.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        if(!history.isEmpty())d.getDialogPane().getButtonTypes().add(undo);
        if(d.showAndWait().orElse(ButtonType.CLOSE)==undo && !history.isEmpty()) {
            try { ExpenseProfile current=budget(); Decision last=history.peek();
                ExpenseProfile restored=engine.undo(current,last.before,last.after);
                history.pop(); completed.remove(last.title); ownedAssets.remove(last.title); writeBudget(restored); updateDashboard();
            } catch(IllegalArgumentException ex){message.setText(ex.getMessage());}
        }
    }
    private void payoffGoal(String title) {
        ExpenseProfile b=budget(); AffordabilityCalculator.Goal g=completed.get(title);
        if(g==null) throw new IllegalArgumentException("Goal not found.");
        boolean child=title.equals("START A FAMILY") && prepaidChildMonthly==0 && g.running>0;
        if(!child && g.principal<=0)throw new IllegalArgumentException("Already paid.");
        double amount=child?12*g.running:g.principal;
        if(b.savings<amount)throw new IllegalArgumentException(String.format("Need $%,.2f in savings; available $%,.2f.",amount,b.savings));
        ExpenseProfile after=child?engine.prepayYear(b,g.running):engine.payoff(b,g);
        double otherPayments=0;
        for(java.util.Map.Entry<String,AffordabilityCalculator.Goal> entry:completed.entrySet())
            if(!entry.getKey().equals(title)) otherPayments+=entry.getValue().payment;
        if(after.expenses+0.000001<otherPayments+after.housing-(child || !g.replacesHousing?completed.values().stream().filter(x->x.replacesHousing).mapToDouble(x->x.payment).sum():0))
            throw new IllegalArgumentException("Monthly expenses must include remaining housing and loan payments.");
        double previousPrepaid=prepaidChildMonthly;
        if(child)prepaidChildMonthly=g.running;
        else completed.put(title,new AffordabilityCalculator.Goal(g.upfront,0,g.running,0,0,0,g.replacesHousing));
        writeBudget(after);
        if(!updateDashboard()) {
            String reason=message.getText(); completed.put(title,g); prepaidChildMonthly=previousPrepaid;
            writeBudget(b); updateDashboard(); throw new IllegalArgumentException(reason);
        }
        history.clear();
    }
    private void questDialog(String title) {
        try {
            ExpenseProfile b=budget(); User u=readUser(); AffordabilityCalculator.Goal g=goals(b).get(title);
            boolean physical=title.equals("HEALTH MILESTONE");
            double readiness=physical?health.calculateHealthScore(u):engine.readiness(b,g);
            ExpenseProfile after=engine.apply(b,g);
            Alert a=new Alert(Alert.AlertType.CONFIRMATION); style(a);a.setTitle(title);a.setHeaderText(title+String.format("  %.0f%%",readiness));
            a.setContentText(physical?String.format("BMI: %.2f. Adult reference range 18.5–24.9. Not a complete health assessment.",u.calculateBMI()):String.format("Upfront: $%,.0f%nMonthly expense change: $%,.0f%nNew debt: $%,.0f%nSavings after: $%,.0f%nMonthly cash flow after: $%,.0f%nStatus score: %d → %d%nEmergency reserve target: $%,.0f%n%nYou may proceed even if affordability is low. Negative savings represent a funding shortfall. Readiness is not a probability.",g.upfront,after.expenses-b.expenses,g.principal,after.savings,after.cashFlow(),gameScore(u,b),
        engine.score(after,health.calculateHealthScore(u),
            assetValue()+purchaseValue(title)),after.expenses*6));
            ButtonType add=new ButtonType(physical?"COMPLETE GOAL":"ADD TO MY LIFE"); a.getButtonTypes().setAll(add,ButtonType.CANCEL);
            if(a.showAndWait().orElse(ButtonType.CANCEL)==add && !completed.containsKey(title)) { history.push(new Decision(title,b,after)); completed.put(title,g);
        ownedAssets.put(title,purchaseValue(title));
        writeBudget(after);updateDashboard(); }
        } catch(IllegalArgumentException ex) { message.setText(ex.getMessage()); }
    }
    private void simulateFuture() {
        try {
            ExpenseProfile b = budget();
            User u = readUser();

            Dialog<ButtonType> d = new Dialog<>();
            style(d);
            d.setTitle("SIMULATE FUTURE");

            TextField m = new TextField("12");
            TextField i = new TextField(Double.toString(b.income));
            TextField s = new TextField(Double.toString(b.savings));
            TextField e = new TextField(Double.toString(b.expenses));

            Label note = new Label(
                "Enter your future income and target savings. " +
                "These replace your current values, not add to them. " +
                "Selected loans are paid off at the end of the timeline.");
            note.setWrapText(true);
            note.setMaxWidth(440);

            VBox inputs = new VBox(12, note,
                field("Months", m),
                field("Future monthly income ($)", i),
                field("Target savings ($)", s),
                field("Monthly expenses ($)", e));

            java.util.Map<String, CheckBox> payoffOptions =
                new java.util.LinkedHashMap<>();

            completed.forEach((title,g) -> {
                if (g.principal > 0) {
                    CheckBox option = new CheckBox(
                        "Pay off " + title + " at target date");
                    payoffOptions.put(title, option);
                    inputs.getChildren().add(option);
                }
            });

            d.getDialogPane().setContent(inputs);
            d.getDialogPane().getButtonTypes()
                .addAll(ButtonType.OK, ButtonType.CANCEL);

            if (d.showAndWait().orElse(ButtonType.CANCEL)
                    != ButtonType.OK) return;

            int months = Integer.parseInt(m.getText());
            if (months < 1 || months > 600)
                throw new IllegalArgumentException(
                    "Enter 1-600 months.");

            double target = Double.parseDouble(s.getText());

            ExpenseProfile projected = engine.project(
                b, number(i), number(e),
                months, completed.values());

            if (prepaidChildMonthly > 0 && months >= 12) {
                projected = new ExpenseProfile(
                    projected.income,
                    projected.expenses + prepaidChildMonthly,
                    projected.savings -
                        Math.max(0,months-12)*prepaidChildMonthly,
                    projected.debt, projected.housing);
            }

            double estimatedSavings = projected.savings;

            ExpenseProfile future = new ExpenseProfile(
                projected.income, projected.expenses,
                target, projected.debt, projected.housing);

            StringBuilder payoffReport = new StringBuilder();

            for (String title : payoffOptions.keySet()) {
                if (!payoffOptions.get(title).isSelected()) continue;

                AffordabilityCalculator.Goal g = completed.get(title);

                double balance = g.principal;

                for (int month=0; month<months; month++) {
                    balance = Math.max(0,
                        balance + balance*g.rate/1200 - g.payment);
                }

                if (balance < 0.01) {
                    payoffReport.append(title)
                        .append(": already paid by target date.\n");
                    continue;
                }

                if (future.savings < balance) {
                    payoffReport.append(String.format(
                        "%s: need $%,.0f more to pay off.%n",
                        title, balance-future.savings));
                    continue;
                }

                AffordabilityCalculator.Goal remaining =
                    new AffordabilityCalculator.Goal(
                        g.upfront,g.payment,g.running,balance,
                        g.rate,Math.max(1,g.months-months),
                        g.replacesHousing);

                future = engine.payoff(future,remaining);

                payoffReport.append(String.format(
                    "%s: paid off $%,.0f%n",title,balance));
            }

            int score = gameScore(u,future);
            String rank = AffordabilityCalculator.rank(score);

            StringBuilder text = new StringBuilder(String.format(
                "FUTURE STATUS - %d MONTHS%n%n" +
                "Monthly income: $%,.0f%n" +
                "Estimated savings from cash flow: $%,.0f%n" +
                "Your savings target: $%,.0f%n" +
                "Extra savings needed: $%,.0f%n" +
                "Savings after selected payoffs: $%,.0f%n" +
                "Remaining debt: $%,.0f%n" +
                "Owned assets: $%,.0f%n" +
                "Net worth: $%,.0f%n" +
                "Monthly expenses: $%,.0f%n" +
                "Monthly cash flow: $%,.0f%n%n" +
                "Score: %d -> %d%nRank: %s%n%n",
                months,future.income,estimatedSavings,target,
                Math.max(0,target-estimatedSavings),
                future.savings,future.debt,assetValue(),
                future.savings+assetValue()-future.debt,
                future.expenses,future.cashFlow(),
                gameScore(u,b),score,rank));

            text.append(payoffReport);
            text.append("\nFUTURE QUEST READINESS\n");

            final ExpenseProfile result = future;

            goals(result).forEach((title,g) -> {
                if (!completed.containsKey(title)) {
                    text.append(String.format("%s: %.0f%%%n",
                        title,title.equals("HEALTH MILESTONE")
                        ? health.calculateHealthScore(u)
                        : engine.readiness(result,g)));
                }
            });

            text.append(
                "\nHypothetical scenario only. " +
                "Original player unchanged. " +
                "Asset values remain constant.");

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            style(alert);
            alert.setHeaderText("FUTURE STATUS");

            PlayerAvatar v = new PlayerAvatar();
            v.update(rank,tone());

            Label output = new Label(text.toString());
            output.setWrapText(true);
            output.setMaxWidth(440);

            ScrollPane details = new ScrollPane(output);
            details.setFitToWidth(true);
            details.setPrefViewportHeight(440);
            details.setPrefViewportWidth(440);

            alert.getDialogPane().setContent(
                new HBox(12,v,details));

            alert.showAndWait();

        } catch (IllegalArgumentException ex) {
            message.setText(ex.getMessage());
        }
    }

    private boolean updateDashboard() {
        try {
            User u=readUser(); ExpenseProfile b=budget(); java.util.Map<String,AffordabilityCalculator.Goal> g=goals(b);
            int score=gameScore(u,b);String standing=AffordabilityCalculator.rank(score);
            scoreLabel.setText(score+" / 1000");statusBar.setProgress(score/1000.0);animateRing(score/1000.0);
            levelNumber.setText(String.format("%02d",PlayerAvatar.level(standing)));rankLabel.setText(standing);avatar.update(standing,tone());playerLabel.setText(u.getName().toUpperCase(java.util.Locale.ROOT));
            metrics[0].setText(String.format("$%,.0f",b.savings));metrics[1].setText(String.format("$%,.0f",b.debt));metrics[2].setText(String.format("$%,.0f/mo",b.income));metrics[3].setText(String.format("$%,.0f",b.savings+assetValue()-b.debt));
            cashFlow.setText(String.format("EXPENSES  $%,.0f/mo     CASH FLOW  $%,.0f/mo",b.expenses,b.cashFlow()));
            quests.getChildren().clear();questTotal=0;
            g.forEach((title,goal)->{if(!completed.containsKey(title))addQuest(title,title.equals("HEALTH MILESTONE")?health.calculateHealthScore(u):engine.readiness(b,goal),"");});
            overall.setText(String.format("OVERALL: %.0f%%",(questTotal+completed.size()*100)/5));message.setText("");return true;
        }catch(IllegalArgumentException ex){message.setText("INPUT ERROR: "+ex.getMessage());return false;}
    }
    private void addQuest(String title,
                          double progress,
                          String description) {
        String icon;
        switch(title) {
            case "HOME OWNERSHIP": icon="M2 10 L12 2 L22 10 V22 H15 V14 H9 V22 H2 Z"; break;
            case "DREAM CAR": icon="M2 10 L5 4 H19 L22 10 V19 H18 V16 H6 V19 H2 Z"; break;
            case "MARRIAGE": icon="M12 21 L2 11 Q-1 2 6 2 Q10 2 12 7 Q14 2 18 2 Q25 2 22 11 Z"; break;
            case "START A FAMILY": icon="M12 2 A6 6 0 1 0 12 14 A6 6 0 1 0 12 2 M4 22 Q4 14 12 14 Q20 14 20 22 Z"; break;
            default: icon="M0 12 H5 L9 3 L14 21 L18 12 H24";
        }
        questTotal+=progress;
        Label heading=styled(title,"quest-title"); heading.setMinWidth(195);
        Label percentage=styled(String.format("%.0f%%",progress),"quest-percent"); percentage.setMinWidth(55);
        ProgressBar bar=new ProgressBar(progress/100); bar.setMaxWidth(Double.MAX_VALUE); HBox.setHgrow(bar,Priority.ALWAYS);
        Label check=styled(progress>=100?"✓":" ","check"); check.setMinWidth(22);
        Label arrow=styled("›","arrow");
        HBox card=new HBox(10,glyph(icon),heading,bar,percentage,check,arrow); card.setAlignment(Pos.CENTER_LEFT); card.getStyleClass().add("quest-card");
        card.setOnMouseClicked(e->questDialog(title));
        quests.getChildren().add(card); VBox.setVgrow(card,Priority.ALWAYS); card.setMaxHeight(Double.MAX_VALUE);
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
