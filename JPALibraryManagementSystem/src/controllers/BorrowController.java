package controllers;

import dao.BookDAO;
import dao.BorrowDAO;
import dao.StudentDAO;
import models.Borrow;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class BorrowController implements Initializable {

    @FXML
    private ComboBox<Integer> booksCombobox;
    @FXML
    private ComboBox<Integer> studentsCombobox;
    @FXML
    private DatePicker borrowDate;
    @FXML
    private DatePicker returnDate;
    @FXML
    private CheckBox status;
    @FXML
    private TableView<Borrow> table;
    @FXML
    private TableColumn<Borrow, Integer> borrowIdTC;
    @FXML
    private TableColumn<Borrow, Integer> bookIdTC;
    @FXML
    private TableColumn<Borrow, Integer> studentIdTC;
    @FXML
    private TableColumn<Borrow, String> borrowDateTC;
    @FXML
    private TableColumn<Borrow, String> returnDateTC;
    @FXML
    private TableColumn<Borrow, Boolean> statusTC;

    private BookDAO bookDAO = new BookDAO();
    private StudentDAO studentDAO = new StudentDAO();
    private BorrowDAO borrowDAO = new BorrowDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        borrowIdTC.setCellValueFactory(new PropertyValueFactory<>("borrowId"));
        bookIdTC.setCellValueFactory(new PropertyValueFactory<>("bookId"));
        studentIdTC.setCellValueFactory(new PropertyValueFactory<>("studentId"));
        borrowDateTC.setCellValueFactory(new PropertyValueFactory<>("borrowDate"));
        returnDateTC.setCellValueFactory(new PropertyValueFactory<>("returnDate"));
        statusTC.setCellValueFactory(new PropertyValueFactory<>("status"));

        loadComboBoxes();

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            if (newVal != null) {
                selectBookById(newVal.getBookId());
                selectStudentById(newVal.getStudentId());

                LocalDate bd = newVal.getBorrowDateAsLocalDate();
                if (bd != null) {
                    borrowDate.setValue(bd);
                }

                LocalDate rd = newVal.getReturnDateAsLocalDate();
                returnDate.setValue(rd);

                status.setSelected(newVal.getStatus());
            }
        });
    }

    private void loadComboBoxes() {
        booksCombobox.getItems().clear();
        studentsCombobox.getItems().clear();

        booksCombobox.getItems().addAll(bookDAO.getAllBooksIds());
        studentsCombobox.getItems().addAll(studentDAO.getAllStudentsIds());
    }

    private void selectBookById(int id) {
        if (booksCombobox.getItems().contains(id)) {
            booksCombobox.setValue(id);
        }
    }

    private void selectStudentById(int id) {
        if (studentsCombobox.getItems().contains(id)) {
            studentsCombobox.setValue(id);
        }
    }

    @FXML
    private void viewHandle(ActionEvent event) {
        List<Borrow> borrows = borrowDAO.findAll();
        table.getItems().setAll(borrows);
    }

    @FXML
    private void borrowHandle(ActionEvent event) {
        if (!borrowValidator()) {
            showWarning("Invalid input", "Missing Data",
                    "Please select book, student, and borrow date");
            return;
        }

        Borrow borrow = new Borrow();
        borrow.setStudentId(studentsCombobox.getValue());
        borrow.setBookId(booksCombobox.getValue());
        borrow.setBorrowDate(borrowDate.getValue());

        boolean success = borrowDAO.insertOne(borrow);
        if (success) {
            showInfo("Success", "Borrow added successfully!");
            clearForm();
            viewHandle(event);
            loadComboBoxes();
        } else {
            showWarning("Error", "Borrow Failed",
                    "Could not borrow the book. Please check if book and student exist.");
        }
    }

    @FXML
    private void returnHandle(ActionEvent event) {
        Borrow selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("No Selection", "No Record Selected",
                    "Please select a borrow record from the table");
            return;
        }

        if (returnDate.getValue() == null || !status.isSelected()) {
            showWarning("Invalid Input", "Missing Data",
                    "Please select both return date and status");
            return;
        }

        selected.setReturnDate(returnDate.getValue());
        selected.setStatus(status.isSelected());

        boolean success = borrowDAO.updateOne(selected);
        if (success) {
            showInfo("Success", "Book returned successfully!");
            clearForm();
            viewHandle(event);
        }
    }

    @FXML
    private void deleteHandle(ActionEvent event) {
        Borrow selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("No Selection", "No Record Selected",
                    "Please select a borrow record from the table");
            return;
        }

        if (showConfirmation("Delete Confirmation", "Are you sure you want to delete this borrow record?")) {
            borrowDAO.deleteOne(selected);
            showInfo("Success", "Borrow record deleted successfully!");
            clearForm();
            viewHandle(event);
        }
    }

    @FXML
    private void borrowedBooksHandle(ActionEvent event) {
        List<Borrow> borrowedBooks = borrowDAO.findBorrowedBooks();

        if (borrowedBooks.isEmpty()) {
            showInfo("Information", "No books are currently borrowed!");
            table.getItems().clear();
        } else {
            table.getItems().setAll(borrowedBooks);
            showInfo("Success", "Showing " + borrowedBooks.size() + " borrowed book(s)");
        }
        clearForm();
    }

    @FXML
    private void searchbyIds(ActionEvent event) {
        if (studentsCombobox.getValue() == null || booksCombobox.getValue() == null) {
            showWarning("Invalid Search", "Missing Selection",
                    "Please select both a Student ID and a Book ID from the dropdown lists before searching.");
            return;
        }

        Integer studentId = studentsCombobox.getValue();
        Integer bookId = booksCombobox.getValue();

        List<Borrow> searchResults = borrowDAO.searchByStudentAndBook(studentId, bookId);

        if (searchResults.isEmpty()) {
            showWarning("No Results", "Record Not Found",
                    "No borrowing record found for Student ID: " + studentId + " and Book ID: " + bookId);
            table.getItems().clear();
        } else {
            table.getItems().setAll(searchResults);
            showInfo("Search Complete", "Found " + searchResults.size() + " borrowing record(s)");
        }
    }

    private boolean borrowValidator() {
        return booksCombobox.getValue() != null
                && studentsCombobox.getValue() != null
                && borrowDate.getValue() != null;
    }

    private void clearForm() {
        booksCombobox.getSelectionModel().clearSelection();
        studentsCombobox.getSelectionModel().clearSelection();
        borrowDate.setValue(null);
        returnDate.setValue(null);
        status.setSelected(false);
        table.getSelectionModel().clearSelection();
    }

    private void showWarning(String title, String header, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private boolean showConfirmation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }
}
