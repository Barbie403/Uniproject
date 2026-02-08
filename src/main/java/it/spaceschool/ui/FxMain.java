package it.spaceschool.ui;

import it.spaceschool.dao.DAOFactory;
import it.spaceschool.service.CourseService;
import it.spaceschool.service.StudentService;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class FxMain extends Application {

    @Override
    public void start(Stage stage) {

        CourseService courseService = new CourseService(DAOFactory.createCourseDAO());
        StudentService studentService = new StudentService(DAOFactory.createStudentDAO());

        BackgroundView background = new BackgroundView();
        AppShell shell = new AppShell(background.getRoot());

        Scene scene = new Scene(shell.getRoot(), 900, 600);

        // safe load of CSS (avoid possible NPE)
        URL css = getClass().getResource("/style.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }

        shell.setContent(new HomeView(shell, courseService, studentService).getRoot());

        stage.setTitle("SpaceSchool");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}