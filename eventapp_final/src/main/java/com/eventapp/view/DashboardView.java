package com.eventapp.view;

import com.eventapp.AppRouter;
import com.eventapp.model.Event;
import com.eventapp.model.Task;
import com.eventapp.model.User;
import com.eventapp.service.AuthService;
import com.eventapp.service.EventService;
import com.eventapp.service.TaskService;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

public class DashboardView extends BorderPane {

    private final User currentUser;

    public DashboardView(User user) {
        this.currentUser = user;
        setPadding(new Insets(18));
        getStyleClass().add("dashboard-root");
        setLeft(buildSidebar());

        if ("admin".equalsIgnoreCase(user.role)) {
            setCenter(buildAdminDashboard());
        } else if ("volunteer".equalsIgnoreCase(user.role)) {
            setCenter(buildVolunteerDashboard());
        } else {
            setCenter(buildAudienceDashboard());
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // SIDEBAR
    // ─────────────────────────────────────────────────────────────────────────
    private VBox buildSidebar() {
        VBox sidebar = new VBox(18);
        sidebar.setPadding(new Insets(22));
        sidebar.setPrefWidth(250);
        sidebar.getStyleClass().add("dashboard-sidebar");

        Label appTitle  = new Label("Event System");
        appTitle.getStyleClass().add("sidebar-title");

        Label roleLabel  = new Label("Role: " + currentUser.role.toUpperCase());
        roleLabel.getStyleClass().add("sidebar-text");

        Label emailLabel = new Label("Email: " + currentUser.email);
        emailLabel.getStyleClass().add("sidebar-text");
        emailLabel.setWrapText(true);

        Button logoutButton = new Button("Logout");
        logoutButton.getStyleClass().add("logout-button");
        logoutButton.setMaxWidth(Double.MAX_VALUE);
        logoutButton.setOnAction(e -> AppRouter.logout());

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        sidebar.getChildren().addAll(appTitle, roleLabel, emailLabel, spacer, logoutButton);
        return sidebar;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // AUDIENCE DASHBOARD
    // ─────────────────────────────────────────────────────────────────────────
    private VBox buildAudienceDashboard() {
        VBox root = new VBox(18);
        root.setPadding(new Insets(0, 0, 0, 18));

        Label title    = new Label("Audience Dashboard");
        title.getStyleClass().add("dashboard-title");
        Label subtitle = new Label("Browse events and register for the ones you want to attend.");
        subtitle.getStyleClass().add("dashboard-subtitle");

        HBox contentRow = new HBox(16);

        // ── All events + Register ──
        VBox allEventsCard = new VBox(12);
        allEventsCard.getStyleClass().add("dashboard-card");
        HBox.setHgrow(allEventsCard, Priority.ALWAYS);

        Label allEventsTitle = new Label("All Events");
        allEventsTitle.getStyleClass().add("section-title");
        Label allEventsHint  = new Label("Select an event then click Register.");
        allEventsHint.getStyleClass().add("dashboard-subtitle");

        ListView<String> allEventsList = new ListView<>();
        allEventsList.setPrefHeight(400);

        Label msgLabel = new Label();
        msgLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold;");

        Button registerButton = new Button("Register for Selected Event");
        registerButton.getStyleClass().add("blue-button");
        registerButton.setMaxWidth(Double.MAX_VALUE);

        List<Integer> alreadyRegistered = EventService.getRegisteredEventIds(currentUser.email);
        List<Event>   allEvents         = EventService.getAllEvents();

        if (allEvents.isEmpty()) {
            allEventsList.getItems().add("No events available yet.");
        } else {
            for (Event event : allEvents) {
                String suffix = alreadyRegistered.contains(event.id) ? "  ✓ Registered" : "";
                allEventsList.getItems().add(
                        "ID: " + event.id + " | " + event.name + " | " + event.date + suffix);
            }
        }

        registerButton.setOnAction(e -> {
            String selected = allEventsList.getSelectionModel().getSelectedItem();
            if (selected == null || !selected.startsWith("ID:")) {
                setMsg(msgLabel, "Please select an event first.", true);
                return;
            }
            int eventId = Integer.parseInt(selected.split("\\|")[0].replace("ID:", "").trim());
            if (EventService.registerForEvent(currentUser.email, eventId)) {
                setMsg(msgLabel, "Successfully registered!", false);
                AppRouter.showDashboard();
            } else {
                setMsg(msgLabel, "You are already registered for this event.", true);
            }
        });

        allEventsCard.getChildren().addAll(allEventsTitle, allEventsHint, allEventsList, registerButton, msgLabel);

        // ── My Registrations ──
        VBox myEventsCard = new VBox(12);
        myEventsCard.getStyleClass().add("dashboard-card");
        myEventsCard.setPrefWidth(320);

        Label myEventsTitle = new Label("My Registrations");
        myEventsTitle.getStyleClass().add("section-title");

        ListView<String> myEventsList = new ListView<>();
        myEventsList.setPrefHeight(400);

        if (alreadyRegistered.isEmpty()) {
            myEventsList.getItems().add("You haven't registered for any event yet.");
        } else {
            for (Event event : allEvents) {
                if (alreadyRegistered.contains(event.id)) {
                    myEventsList.getItems().add(event.name + "\n" + event.date);
                }
            }
        }
        myEventsCard.getChildren().addAll(myEventsTitle, myEventsList);

        contentRow.getChildren().addAll(allEventsCard, myEventsCard);
        root.getChildren().addAll(title, subtitle, contentRow);
        return root;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // VOLUNTEER DASHBOARD
    // ─────────────────────────────────────────────────────────────────────────
    private VBox buildVolunteerDashboard() {
        VBox root = new VBox(18);
        root.setPadding(new Insets(0, 0, 0, 18));

        Label title    = new Label("Volunteer Dashboard");
        title.getStyleClass().add("dashboard-title");
        Label subtitle = new Label("Manage your tasks and see who has registered for events.");
        subtitle.getStyleClass().add("dashboard-subtitle");

        HBox contentRow = new HBox(16);

        // ── Tasks ──
        VBox taskCard = new VBox(12);
        taskCard.getStyleClass().add("dashboard-card");
        HBox.setHgrow(taskCard, Priority.ALWAYS);

        Label sectionTitle = new Label("My Tasks");
        sectionTitle.getStyleClass().add("section-title");

        ListView<String> taskList = new ListView<>();
        taskList.setPrefHeight(360);
        refreshVolunteerTaskList(taskList);

        TextField selectedTaskIdField = new TextField();
        selectedTaskIdField.setPromptText("Selected task ID");
        selectedTaskIdField.setEditable(false);

        Label messageLabel = new Label();
        messageLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold;");

        Button completeButton = new Button("Mark Completed");
        completeButton.getStyleClass().add("green-button");
        completeButton.setMaxWidth(Double.MAX_VALUE);

        Button skipButton = new Button("Skip Task");
        skipButton.setStyle("-fx-background-color: #f59e0b; -fx-text-fill: white; -fx-background-radius: 12;");
        skipButton.setMaxWidth(Double.MAX_VALUE);

        taskList.setOnMouseClicked(e -> {
            String selected = taskList.getSelectionModel().getSelectedItem();
            if (selected != null && selected.startsWith("ID:")) {
                int id = Integer.parseInt(selected.split("\\|")[0].replace("ID:", "").trim());
                selectedTaskIdField.setText(String.valueOf(id));
                messageLabel.setText("");
            }
        });

        completeButton.setOnAction(e -> {
            String idText = selectedTaskIdField.getText().trim();
            if (idText.isEmpty()) { setMsg(messageLabel, "Select a task first.", true); return; }
            TaskService.updateTaskStatus(Integer.parseInt(idText), "Completed");
            AppRouter.showDashboard();
        });

        skipButton.setOnAction(e -> {
            String idText = selectedTaskIdField.getText().trim();
            if (idText.isEmpty()) { setMsg(messageLabel, "Select a task first.", true); return; }
            TaskService.updateTaskStatus(Integer.parseInt(idText), "Skipped");
            AppRouter.showDashboard();
        });

        taskCard.getChildren().addAll(sectionTitle, taskList, selectedTaskIdField, completeButton, skipButton, messageLabel);

        // ── Audience Registrations panel ──
        VBox regCard = new VBox(12);
        regCard.getStyleClass().add("dashboard-card");
        regCard.setPrefWidth(360);

        Label regTitle = new Label("Audience Registrations");
        regTitle.getStyleClass().add("section-title");
        Label regHint  = new Label("Who has signed up for each event:");
        regHint.getStyleClass().add("dashboard-subtitle");

        ListView<String> regList = new ListView<>();
        regList.setPrefHeight(400);

        List<String> summaries = EventService.getAllRegistrationSummaries();
        if (summaries.isEmpty()) {
            regList.getItems().add("No audience members have registered yet.");
        } else {
            regList.getItems().addAll(summaries);
        }

        regCard.getChildren().addAll(regTitle, regHint, regList);
        contentRow.getChildren().addAll(taskCard, regCard);
        root.getChildren().addAll(title, subtitle, contentRow);
        return root;
    }

    private void refreshVolunteerTaskList(ListView<String> taskList) {
        taskList.getItems().clear();
        List<Task> tasks = TaskService.getTasksForVolunteer(currentUser.email);
        if (tasks.isEmpty()) {
            taskList.getItems().add("No tasks assigned yet.");
        } else {
            for (Task task : tasks) {
                taskList.getItems().add("ID: " + task.id + " | " + task.title + " | Status: " + task.status);
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // ADMIN DASHBOARD
    // ─────────────────────────────────────────────────────────────────────────
    private VBox buildAdminDashboard() {
        VBox root = new VBox(18);
        root.setPadding(new Insets(0, 0, 0, 18));

        Label title    = new Label("Admin Dashboard");
        title.getStyleClass().add("dashboard-title");
        Label subtitle = new Label("Full control: manage events, tasks, approvals, and users.");
        subtitle.getStyleClass().add("dashboard-subtitle");

        // Top row: Event CRUD | Task Management
        HBox topRow = new HBox(16);
        VBox eventCard = buildAdminEventCard();
        VBox taskCard  = buildAdminTaskCard();
        HBox.setHgrow(eventCard, Priority.ALWAYS);
        HBox.setHgrow(taskCard,  Priority.ALWAYS);
        topRow.getChildren().addAll(eventCard, taskCard);

        // Bottom row: Volunteer Approvals | Audience Registrations | User List
        HBox bottomRow = new HBox(16);
        VBox approvalCard = buildAdminApprovalCard();
        VBox regCard      = buildAdminRegistrationCard();
        VBox userCard     = buildAdminUserCard();
        HBox.setHgrow(approvalCard, Priority.ALWAYS);
        HBox.setHgrow(regCard,      Priority.ALWAYS);
        HBox.setHgrow(userCard,     Priority.ALWAYS);
        bottomRow.getChildren().addAll(approvalCard, regCard, userCard);

        root.getChildren().addAll(title, subtitle, topRow, bottomRow);
        return root;
    }

    // ── Admin: Event CRUD ────────────────────────────────────────────────────
    private VBox buildAdminEventCard() {
        VBox card = new VBox(12);
        card.getStyleClass().add("dashboard-card");
        card.setPrefWidth(450);

        Label cardTitle = new Label("Event CRUD");
        cardTitle.getStyleClass().add("section-title");

        TextField nameField = new TextField();
        nameField.setPromptText("Event name");
        TextField dateField = new TextField();
        dateField.setPromptText("Event date (e.g. 2026-04-15)");

        Label messageLabel = new Label();
        messageLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold;");

        ListView<String> eventList = new ListView<>();
        eventList.setPrefHeight(260);
        refreshAdminEventList(eventList);

        Button addButton    = new Button("Add");
        Button updateButton = new Button("Update");
        Button deleteButton = new Button("Delete");

        addButton.getStyleClass().add("blue-button");
        updateButton.getStyleClass().add("green-button");
        deleteButton.setStyle("-fx-background-color: #dc2626; -fx-text-fill: white; -fx-background-radius: 12;");

        HBox btnRow = new HBox(8, addButton, updateButton, deleteButton);
        HBox.setHgrow(addButton,    Priority.ALWAYS);
        HBox.setHgrow(updateButton, Priority.ALWAYS);
        HBox.setHgrow(deleteButton, Priority.ALWAYS);
        addButton.setMaxWidth(Double.MAX_VALUE);
        updateButton.setMaxWidth(Double.MAX_VALUE);
        deleteButton.setMaxWidth(Double.MAX_VALUE);

        addButton.setOnAction(e -> {
            String name = nameField.getText().trim();
            String date = dateField.getText().trim();
            if (name.isEmpty() || date.isEmpty()) { setMsg(messageLabel, "Enter event name and date.", true); return; }
            EventService.addEvent(name, date);
            AppRouter.showDashboard();
        });

        updateButton.setOnAction(e -> {
            String selected = eventList.getSelectionModel().getSelectedItem();
            if (selected == null || !selected.startsWith("ID:")) { setMsg(messageLabel, "Select an event first.", true); return; }
            String name = nameField.getText().trim();
            String date = dateField.getText().trim();
            if (name.isEmpty() || date.isEmpty()) { setMsg(messageLabel, "Enter event name and date.", true); return; }
            int id = Integer.parseInt(selected.split("\\|")[0].replace("ID:", "").trim());
            EventService.updateEvent(id, name, date);
            AppRouter.showDashboard();
        });

        deleteButton.setOnAction(e -> {
            String selected = eventList.getSelectionModel().getSelectedItem();
            if (selected == null || !selected.startsWith("ID:")) { setMsg(messageLabel, "Select an event first.", true); return; }
            int id = Integer.parseInt(selected.split("\\|")[0].replace("ID:", "").trim());
            EventService.deleteEvent(id);
            AppRouter.showDashboard();
        });

        eventList.setOnMouseClicked(e -> {
            String selected = eventList.getSelectionModel().getSelectedItem();
            if (selected != null && selected.startsWith("ID:")) {
                int id = Integer.parseInt(selected.split("\\|")[0].replace("ID:", "").trim());
                for (Event event : EventService.getAllEvents()) {
                    if (event.id == id) { nameField.setText(event.name); dateField.setText(event.date); break; }
                }
                messageLabel.setText("");
            }
        });

        card.getChildren().addAll(cardTitle, nameField, dateField, btnRow, messageLabel, eventList);
        return card;
    }

    private void refreshAdminEventList(ListView<String> eventList) {
        eventList.getItems().clear();
        List<Event> allEvents = EventService.getAllEvents();
        if (allEvents.isEmpty()) {
            eventList.getItems().add("No events created yet.");
        } else {
            for (Event event : allEvents) {
                eventList.getItems().add("ID: " + event.id + " | " + event.name + " | " + event.date);
            }
        }
    }

    // ── Admin: Task Management ───────────────────────────────────────────────
    private VBox buildAdminTaskCard() {
        VBox card = new VBox(12);
        card.getStyleClass().add("dashboard-card");
        card.setPrefWidth(500);

        Label cardTitle = new Label("Task Management");
        cardTitle.getStyleClass().add("section-title");

        TextField taskField = new TextField();
        taskField.setPromptText("Task title");

        List<User> volunteers = AuthService.getVolunteers();

        ComboBox<String> volunteerBox = new ComboBox<>();
        volunteerBox.setPromptText("Assign to volunteer");
        for (User v : volunteers) volunteerBox.getItems().add(v.email);

        Label messageLabel = new Label();
        messageLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold;");

        ListView<String> taskList = new ListView<>();
        taskList.setPrefHeight(200);
        refreshAdminTaskList(taskList);

        TextField selectedTaskIdField = new TextField();
        selectedTaskIdField.setPromptText("Selected task ID");
        selectedTaskIdField.setEditable(false);

        ComboBox<String> reassignBox = new ComboBox<>();
        reassignBox.setPromptText("Reassign skipped task to…");
        for (User v : volunteers) reassignBox.getItems().add(v.email);

        Button assignButton   = new Button("Assign Task");
        Button deleteBtn      = new Button("Delete Task");
        Button reassignButton = new Button("Reassign Skipped");

        assignButton.getStyleClass().add("green-button");
        deleteBtn.setStyle("-fx-background-color: #dc2626; -fx-text-fill: white; -fx-background-radius: 12;");
        reassignButton.setStyle("-fx-background-color: #f59e0b; -fx-text-fill: white; -fx-background-radius: 12;");
        assignButton.setMaxWidth(Double.MAX_VALUE);
        deleteBtn.setMaxWidth(Double.MAX_VALUE);
        reassignButton.setMaxWidth(Double.MAX_VALUE);

        taskList.setOnMouseClicked(e -> {
            String selected = taskList.getSelectionModel().getSelectedItem();
            if (selected != null && selected.startsWith("ID:")) {
                selectedTaskIdField.setText(
                        selected.split("\\|")[0].replace("ID:", "").trim());
                messageLabel.setText("");
            }
        });

        assignButton.setOnAction(e -> {
            String taskTitle = taskField.getText().trim();
            String vol = volunteerBox.getValue();
            if (taskTitle.isEmpty()) { setMsg(messageLabel, "Enter a task title.", true); return; }
            if (vol == null)         { setMsg(messageLabel, "Select a volunteer.", true); return; }
            if (!TaskService.assignTask(taskTitle, vol)) { setMsg(messageLabel, "Assignment failed.", true); return; }
            AppRouter.showDashboard();
        });

        deleteBtn.setOnAction(e -> {
            String idText = selectedTaskIdField.getText().trim();
            if (idText.isEmpty()) { setMsg(messageLabel, "Select a task first.", true); return; }
            TaskService.deleteTask(Integer.parseInt(idText));
            AppRouter.showDashboard();
        });

        reassignButton.setOnAction(e -> {
            String idText = selectedTaskIdField.getText().trim();
            String newVol = reassignBox.getValue();
            if (idText.isEmpty()) { setMsg(messageLabel, "Select a task first.", true); return; }
            if (newVol == null)   { setMsg(messageLabel, "Select a volunteer.", true); return; }
            int taskId = Integer.parseInt(idText);
            for (Task task : TaskService.getAllTasks()) {
                if (task.id == taskId) {
                    if (!"Skipped".equalsIgnoreCase(task.status)) {
                        setMsg(messageLabel, "Only skipped tasks can be reassigned.", true); return;
                    }
                    TaskService.reassignTask(taskId, newVol);
                    AppRouter.showDashboard();
                    return;
                }
            }
            setMsg(messageLabel, "Task not found.", true);
        });

        card.getChildren().addAll(
                cardTitle, taskField, volunteerBox, assignButton,
                taskList, selectedTaskIdField, reassignBox, reassignButton, deleteBtn, messageLabel
        );
        return card;
    }

    private void refreshAdminTaskList(ListView<String> taskList) {
        taskList.getItems().clear();
        List<Task> allTasks = TaskService.getAllTasks();
        if (allTasks.isEmpty()) {
            taskList.getItems().add("No tasks assigned yet.");
        } else {
            for (Task task : allTasks) {
                taskList.getItems().add("ID: " + task.id + " | " + task.title
                        + " | " + task.assignedTo + " | Status: " + task.status);
            }
        }
    }

    // ── Admin: Volunteer Approval Panel (NEW) ────────────────────────────────
    private VBox buildAdminApprovalCard() {
        VBox card = new VBox(12);
        card.getStyleClass().add("dashboard-card");

        Label cardTitle = new Label("Volunteer Approvals");
        cardTitle.getStyleClass().add("section-title");

        Label hint = new Label("Pending volunteers waiting for approval:");
        hint.getStyleClass().add("dashboard-subtitle");

        ListView<String> pendingList = new ListView<>();
        pendingList.setPrefHeight(180);

        Label messageLabel = new Label();
        messageLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold;");

        Button approveButton = new Button("✔  Approve");
        approveButton.getStyleClass().add("green-button");
        approveButton.setMaxWidth(Double.MAX_VALUE);

        Button rejectButton = new Button("✘  Reject / Delete");
        rejectButton.setStyle("-fx-background-color: #dc2626; -fx-text-fill: white; -fx-background-radius: 12;");
        rejectButton.setMaxWidth(Double.MAX_VALUE);

        // Load pending volunteers
        List<User> pending = AuthService.getPendingVolunteers();
        if (pending.isEmpty()) {
            pendingList.getItems().add("No pending volunteers.");
        } else {
            for (User u : pending) {
                pendingList.getItems().add("ID: " + u.id + " | " + u.email);
            }
        }

        approveButton.setOnAction(e -> {
            String selected = pendingList.getSelectionModel().getSelectedItem();
            if (selected == null || !selected.startsWith("ID:")) {
                setMsg(messageLabel, "Select a volunteer first.", true); return;
            }
            int id = Integer.parseInt(selected.split("\\|")[0].replace("ID:", "").trim());
            AuthService.approveVolunteer(id);
            setMsg(messageLabel, "Volunteer approved!", false);
            AppRouter.showDashboard();
        });

        rejectButton.setOnAction(e -> {
            String selected = pendingList.getSelectionModel().getSelectedItem();
            if (selected == null || !selected.startsWith("ID:")) {
                setMsg(messageLabel, "Select a volunteer first.", true); return;
            }
            int id = Integer.parseInt(selected.split("\\|")[0].replace("ID:", "").trim());
            AuthService.rejectVolunteer(id);
            setMsg(messageLabel, "Volunteer rejected.", false);
            AppRouter.showDashboard();
        });

        card.getChildren().addAll(cardTitle, hint, pendingList, approveButton, rejectButton, messageLabel);
        return card;
    }

    // ── Admin: Audience Registrations ────────────────────────────────────────
    private VBox buildAdminRegistrationCard() {
        VBox card = new VBox(12);
        card.getStyleClass().add("dashboard-card");

        Label cardTitle = new Label("Audience Registrations");
        cardTitle.getStyleClass().add("section-title");
        Label hint = new Label("Audience members per event:");
        hint.getStyleClass().add("dashboard-subtitle");

        ListView<String> regList = new ListView<>();
        regList.setPrefHeight(180);

        List<String> summaries = EventService.getAllRegistrationSummaries();
        if (summaries.isEmpty()) {
            regList.getItems().add("No registrations yet.");
        } else {
            regList.getItems().addAll(summaries);
        }

        card.getChildren().addAll(cardTitle, hint, regList);
        return card;
    }

    // ── Admin: User List ─────────────────────────────────────────────────────
    private VBox buildAdminUserCard() {
        VBox card = new VBox(12);
        card.getStyleClass().add("dashboard-card");

        Label cardTitle = new Label("Registered Users");
        cardTitle.getStyleClass().add("section-title");
        Label hint = new Label("All active users (email | role):");
        hint.getStyleClass().add("dashboard-subtitle");

        ListView<String> userList = new ListView<>();
        userList.setPrefHeight(180);

        List<User> volunteers = AuthService.getVolunteers();
        List<User> audience   = AuthService.getAudienceUsers();

        if (volunteers.isEmpty() && audience.isEmpty()) {
            userList.getItems().add("No users found.");
        } else {
            for (User u : volunteers) userList.getItems().add(u.email + " | VOLUNTEER");
            for (User u : audience)   userList.getItems().add(u.email + " | AUDIENCE");
        }

        card.getChildren().addAll(cardTitle, hint, userList);
        return card;
    }

    // ── Helper ───────────────────────────────────────────────────────────────
    private void setMsg(Label label, String text, boolean isError) {
        label.setText(text);
        label.setStyle(isError
                ? "-fx-text-fill: #dc2626; -fx-font-size: 13px; -fx-font-weight: bold;"
                : "-fx-text-fill: #16a34a; -fx-font-size: 13px; -fx-font-weight: bold;");
    }
}
