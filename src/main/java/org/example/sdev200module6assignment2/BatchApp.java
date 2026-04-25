package org.example.sdev200module6assignment2;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.*;

// Insert Batch vs nonBatch comparer
// This application compares the time it takes for a batched SQL insert query to run
// against a non batched SQL query
// Chad Swift
// SDEV200-50P
// Module 6 Assignment 2

public class BatchApp extends Application {
    // set main message here
    Text primaryMessage = new Text();
    // set secondary message for second screen here
    Text secondaryMessage = new Text();
    // set message field here
    TextArea messageField = new TextArea();

    // add combobox for drivers
    ComboBox<String> driverComboBox = new ComboBox<>();
    // add combobox for the URLs
    ComboBox<String> dataBaseUrlComboBox = new ComboBox<>();
    // create connect to db button
    Button connectToDBButton = new Button("Connect to DB");

    // create connection, set it to null to start
    Connection connection = null;

    // set username
    TextField userNameField = new TextField();
    // set password
    PasswordField passwordField = new PasswordField();

    @Override
    public void start(Stage stage) throws IOException {
        // center the primary message
        primaryMessage.setTextAlignment(TextAlignment.CENTER);
        // make the field have a default height
        messageField.setPrefHeight(200);

        // make pane
        StackPane mainPane = new StackPane();

        // make VBox
        VBox mainBox = new VBox();

        // create the box for the message
        HBox messageBox = new HBox();
        // center it, set the size
        messageBox.setAlignment(Pos.CENTER);
        messageBox.setMinSize(250, 30);
        // make box for the message and the connect button
        HBox messageAndConnectBox = new HBox();
        // create connect button
        Button connectToDataBaseBtn = new Button("Connect to Database");
        // add the primary message to the messagebox
        messageBox.getChildren().add(primaryMessage);
        // add the messagebox and the connect to databases button to the box
        messageAndConnectBox.getChildren().addAll(messageBox, connectToDataBaseBtn);

        // updatebutton box
        HBox updateBtnBox = new HBox();

        // center it
        updateBtnBox.setAlignment(Pos.CENTER);

        // create bottom buttons
        Button batchUpdateBtn = new Button("Batch Update");
        Button nonBatchUpdateBtn = new Button("Non-Batch Update");

        // add the buttons to the button box
        updateBtnBox.getChildren().addAll(batchUpdateBtn, nonBatchUpdateBtn);

        // add all the HBox to the VBox
        mainBox.getChildren().addAll(messageAndConnectBox, messageField, updateBtnBox);

        // add the VBox to the pane
        mainPane.getChildren().add(mainBox);
        // add the pane to the new scene
        Scene mainWindow = new Scene(mainPane, 385, 260);

        // set the title
        stage.setTitle("Exercise35_01");
        // add the scene to the stage
        stage.setScene(mainWindow);

        // show the stage
        stage.show();

        // event handling for the 3 buttons on this screen
        connectToDataBaseBtn.setOnAction(e -> openQueryWindow());
        batchUpdateBtn.setOnAction(e -> processBatch(connection));
        nonBatchUpdateBtn.setOnAction(e -> processNonBatch(connection));

    }

    /**
     * method for opening secondary dialog box
     */
    private void openQueryWindow() {

        // create a new stage
        Stage secondStage = new Stage();

        // create a new pane
        VBox pane = new VBox();

        // set the driver combobox width
        driverComboBox.setMinWidth(200);
        // set the url combobox width
        dataBaseUrlComboBox.setMinWidth(200);

        // create labels for all of the fields on this page
        Label driverFieldBoxLabel = new Label("JDBC Drive");
        Label dataBaseUrlLabel = new Label("Database URL");
        Label userNameFieldLabel = new Label("Username");
        Label passwordFieldLabel = new Label("Password");
        Button closeDialogButton = new Button("Close Dialog");

        // set spacing constant
        int SPACING = 8;

        // create hbox for second row
        HBox jdbcBox = new HBox();
        // create hbox for third row
        HBox dataBaseUserBox = new HBox();
        // create hbox for fourth row
        HBox userNameBox = new HBox();
        // create hbox for fifth row
        HBox passwordBox = new HBox();
        // create hbox for connect button
        HBox connectBox = new HBox();
        // create hbox for close button
        HBox closeBox = new HBox();

        // add in the choices for the drivers
        driverComboBox.getItems().addAll("com.mysql.cj.jdbc.Driver", "com.mysql.cj.jdbc.NonRegisteringDriver", "com.mysql.jdbc.Driver");
        // add in the choices for the url
        dataBaseUrlComboBox.getItems().addAll("jdbc:mysql://localhost:3306/mysql", "jdbc:mysql://localhost/mysql");

        // add all the stuff to the hboxes
        jdbcBox.getChildren().addAll(driverFieldBoxLabel, driverComboBox);
        dataBaseUserBox.getChildren().addAll(dataBaseUrlLabel, dataBaseUrlComboBox);
        userNameBox.getChildren().addAll(userNameFieldLabel, userNameField);
        passwordBox.getChildren().addAll(passwordFieldLabel, passwordField);
        connectBox.getChildren().add(connectToDBButton);
        closeBox.getChildren().add(closeDialogButton);

        // some positioning and spacing
        connectBox.setAlignment(Pos.CENTER_RIGHT);
        closeBox.setAlignment(Pos.CENTER);
        jdbcBox.setSpacing(SPACING);
        dataBaseUserBox.setSpacing(SPACING);
        userNameBox.setSpacing(SPACING);
        passwordBox.setSpacing(SPACING);
        connectBox.setSpacing(SPACING);
        closeBox.setSpacing(SPACING);

        // add in all of the horizontal rows to the vertical path
        pane.getChildren().addAll(secondaryMessage, jdbcBox, dataBaseUserBox, userNameBox, passwordBox, connectBox, closeBox);
        // add padding
        pane.setPadding(new Insets(8,8, 8, 8));
        // add spacing
        pane.setSpacing(SPACING);

        // create scene
        Scene scene = new Scene(pane, 400, 230);

        // set the title
        secondStage.setTitle("Connect to DB");
        // add the scene to the new stage
        secondStage.setScene(scene);

        // show the new stage
        secondStage.show();

        // events for the buttons on this page
        closeDialogButton.setOnAction(e -> secondStage.close());
        connectToDBButton.setOnAction(e -> setConnection());

    }

    /**
     * Method for setting the connection
     */
    private void setConnection() {

        try {
            // grab the driver from the combobox
            Class.forName(driverComboBox.getValue());
        } catch (ClassNotFoundException e) {
            // make the message display the error if it's an error
            secondaryMessage.setText(e.getMessage());
        }

        // grab the url
        String url = dataBaseUrlComboBox.getValue();

        try {
            // create the connection based on the url, the username, and the password
            connection = DriverManager.getConnection(url, userNameField.getText(), passwordField.getText());
            // set the message on this screen to show success method
            secondaryMessage.setText("Successfully Connected to " + url);
        } catch (SQLException e) {
            // set it to an error message if there is an error
            secondaryMessage.setText(e.getMessage());
        }

    }

    /**
     * Method that processes a batch of SQL statements
     * @param connection passed in connection from main application
     */
    private void processBatch(Connection connection) {
        // if the connection is still null
        if (connection == null) {
            // set the text to a reject message and return early
            primaryMessage.setText("Connection must be set first");
            return;
        }

        try {
            // start the timer
            long start = System.currentTimeMillis();
            // define the query
            String query = "insert into Temp (num1, num2, num3) values (?, ?, ?)";

            // make prepared statement with the query
            PreparedStatement preparedStatement = connection.prepareStatement(query);

            // set 1000 records by adding them to the batch
            for (int i = 0; i < 1000; i++) {
                preparedStatement.setDouble(1, Math.random());
                preparedStatement.setDouble(2, Math.random());
                preparedStatement.setDouble(3, Math.random());
            }

            // execute the batch
            preparedStatement.executeBatch();

            // stop timer
            long end = System.currentTimeMillis();

            // set success message
            primaryMessage.setText("Batch Update Succeeded");

            // grab whatever text that is currently in the messageField
            String currentText = messageField.getText();

            // set the messagefield to whatever is in there plus new information based on the time it took to run the batch
            messageField.setText(currentText += "Batch Update Completed\nThe Elapsed time is " + (end - start) + "\n\n");

        } catch (SQLException e) {
            // set the message to whatever the error is if there is an error
            primaryMessage.setText(e.getMessage());
        }
    }

    /**
     * Method that processes SQL statements in a non-batch capacity
     * @param connection passed in connection from the main application
     */
    private void processNonBatch(Connection connection) {
        // check if the connection is null
        if (connection == null) {
            // set a reject message and return early
            primaryMessage.setText("Connection must be set first");
            return;
        }

        try {
            // start the timer
            long start = System.currentTimeMillis();
            // this is the query to use
            String query = "insert into Temp (num1, num2, num3) values (?, ?, ?)";

            // make a prepared statement
            PreparedStatement preparedStatement = connection.prepareStatement(query);

            // create 1000 records, but this time executeUpdate without batch
            for (int i = 0; i < 1000; i++) {
                preparedStatement.setDouble(1, Math.random());
                preparedStatement.setDouble(2, Math.random());
                preparedStatement.setDouble(3, Math.random());
                preparedStatement.executeUpdate();
            }

            // end timer
            long end = System.currentTimeMillis();

            // set success message
            primaryMessage.setText("Non-Batch Update Succeeded");

            // grab whatever is currently in the messagefield
            String currentText = messageField.getText();

            // set the messagefield to whtaever is in there plus more information about the non-batched inserts
            messageField.setText(currentText += "Non-Batch Update Completed\nThe Elapsed time is " + (end - start) + "\n\n");

        } catch (SQLException e) {
            // set the message to an error if there is one
            primaryMessage.setText(e.getMessage());
        }
    }

}



