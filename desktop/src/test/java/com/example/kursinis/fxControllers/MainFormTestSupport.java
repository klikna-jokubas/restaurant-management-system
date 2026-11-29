package com.example.kursinis.fxControllers;

import javafx.application.Platform;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

final class MainFormTestSupport {

    private MainFormTestSupport() {
    }

    /** Paleidžia JavaFX (be jo negalima kurti valdiklių). */
    static void startJavaFx() {
        try {
            Platform.startup(() -> { });
        } catch (IllegalStateException alreadyStarted) {
        }
    }

    /** Sukuria MainForm ir vietoj FXML į visus @FXML laukus įdeda naujus valdiklius. */
    static MainForm newMainFormWithControls() {
        MainForm form = new MainForm();
        for (Field field : MainForm.class.getDeclaredFields()) {
            if (field.isAnnotationPresent(FXML.class)) {
                set(form, field.getName(), newControl(field.getType()));
            }
        }
        return form;
    }

    private static Object newControl(Class<?> type) {
        if (type == TableView.class) return new TableView<>();
        if (type == TableColumn.class) return new TableColumn<>();
        if (type == TextField.class) return new TextField();
        if (type == ComboBox.class) return new ComboBox<>();
        if (type == Button.class) return new Button();
        if (type == Tab.class) return new Tab();
        throw new IllegalArgumentException("Nežinomas valdiklio tipas: " + type);
    }

    @SuppressWarnings("unchecked")
    static <T> T get(Object target, String fieldName) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return (T) field.get(target);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static void set(Object target, String fieldName, Object value) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static void call(Object target, String methodName) {
        try {
            Method method = target.getClass().getDeclaredMethod(methodName);
            method.setAccessible(true);
            method.invoke(target);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static Object cellValue(MainForm form, String columnField, Object item) {
        TableColumn column = get(form, columnField);
        var features = new TableColumn.CellDataFeatures(column.getTableView(), column, item);
        ObservableValue value = (ObservableValue) column.getCellValueFactory().call(features);
        return value.getValue();
    }
}