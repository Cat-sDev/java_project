package  application.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;

public class MedicamentController {
    @FXML
    private TextField txtNome;
    @FXML
    private void handleClick() {
        System.out.println("Clicked");
    }
}