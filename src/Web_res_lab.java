
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import java.net.URL;
import java.net.URLConnection;
import java.net.URI;

public class Web_res_lab extends Frame implements ActionListener {
    Button exitButton = new Button("Exit");
    Button searchButton = new Button("Search");
    TextArea textArea = new TextArea();

    public Web_res_lab() {
        super("My Window");
        setLayout(null);
        setBackground(new Color(150, 200, 100));
        setSize(450, 250);
        exitButton.setBounds(110, 190, 100, 20);
        exitButton.addActionListener(this);
        add(exitButton);
        searchButton.setBounds(110, 165, 100, 20);
        searchButton.addActionListener(this);
        add(searchButton);
        textArea.setBounds(20, 50, 300, 100);
        add(textArea);
        setLocationRelativeTo(null);
        setVisible(true);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent we) {
                System.exit(0);
            }
        });
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == exitButton) {
            System.exit(0);
        } else if (ae.getSource() == searchButton) {
            String[] keywords = textArea.getText().split(",");
            ArrayList<File> files = new ArrayList<>(Arrays.asList(new File("c:/work/source_html").listFiles()));
            textArea.setText("");

            File bestMatchFile = null;
            int maxCoincidence = -1;

            for (File file : files) {
                int coincidenceCount = testUrl(file, keywords);
                textArea.append("\n" + file.getName() + " :" + coincidenceCount);

                if (coincidenceCount > maxCoincidence) {
                    maxCoincidence = coincidenceCount;
                    bestMatchFile = file;
                }
            }

            // Открываем файл с наибольшим числом совпадений в браузере
            if (bestMatchFile != null && maxCoincidence > 0) {
                openInBrowser(bestMatchFile);
                textArea.append("\n\nOpening: " + bestMatchFile.getName());
            } else {
                textArea.append("\n\nNo matches found.");
            }
        }
    }

    private int testUrl(File file, String[] keywords) {
        int results = 0;
        try {
            URL url = file.toURI().toURL();
            URLConnection connection = url.openConnection();
            StringBuilder htmlContent = new StringBuilder();

            try (BufferedInputStream bis = new BufferedInputStream(connection.getInputStream());
                 BufferedReader reader = new BufferedReader(new InputStreamReader(bis))) {

                String line;
                while ((line = reader.readLine()) != null) {
                    htmlContent.append(line).append("\n");
                }
            }

            String content = htmlContent.toString().toLowerCase();

            for (String keyword : keywords) {
                String cleanKeyword = keyword.trim().toLowerCase();
                if (!cleanKeyword.isEmpty() && content.contains(cleanKeyword)) {
                    results++;
                }
            }

        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
            return -1;
        }
        return results;
    }

    private void openInBrowser(File file) {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(file.toURI());
            }
        } catch (IOException e) {
            System.out.println("Error opening browser: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        // Проверяем и создаем директорию с HTML файлами
        new Web_res_lab();
    }
}