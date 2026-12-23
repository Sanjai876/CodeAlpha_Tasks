import java.awt.BorderLayout;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.swing.*;

public class AIChatbot {
    static final Path FILE = Path.of("faq.txt");
    static final Map<String, String> faq = new LinkedHashMap<>();
    static final Set<String> STOP = Set.of("a", "an", "the", "is", "are", "do", "does", "you", "your",
            "i", "can", "to", "of", "what", "how", "me", "please");

    public static void main(String[] args) {
        faq.put("hello hi hey", "Hello! Ask me a question.");
        faq.put("your name", "I am JavaBot.");
        faq.put("what is java", "Java is an object-oriented, platform-independent language.");
        faq.put("what is oop", "OOP organises code into objects: encapsulation, inheritance, polymorphism, abstraction.");
        faq.put("internship duration", "Please check your offer letter for the duration.");
        faq.put("bye goodbye", "Goodbye! Have a nice day.");
        load();
        SwingUtilities.invokeLater(AIChatbot::createUI);
    }

    static void createUI() {
        JFrame frame = new JFrame("JavaBot");
        JTextArea chat = new JTextArea("Bot: Hi! Teach me with: teach: question = answer\n");
        chat.setEditable(false);
        chat.setLineWrap(true);
        chat.setWrapStyleWord(true);
        JTextField input = new JTextField();
        JButton send = new JButton("Send");
        Runnable action = () -> {
            String text = input.getText().trim();
            if (text.isEmpty()) return;
            chat.append("You: " + text + "\nBot: " + reply(text) + "\n");
            input.setText("");
        };
        send.addActionListener(e -> action.run());
        input.addActionListener(e -> action.run());
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(input, BorderLayout.CENTER);
        bottom.add(send, BorderLayout.EAST);
        frame.add(new JScrollPane(chat), BorderLayout.CENTER);
        frame.add(bottom, BorderLayout.SOUTH);
        frame.setSize(450, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    // NLP: lowercase, strip punctuation, tokenize, remove stop words
    static Set<String> tokens(String s) {
        Set<String> t = new HashSet<>(Arrays.asList(s.toLowerCase().replaceAll("[^a-z0-9 ]", " ").split("\\s+")));
        t.removeAll(STOP);
        t.remove("");
        return t;
    }

    static String reply(String text) {
        if (text.toLowerCase().startsWith("teach:")) {
            String[] p = text.substring(6).split("=", 2);
            if (p.length < 2 || p[0].isBlank() || p[1].isBlank()) return "Use: teach: question = answer";
            faq.put(p[0].trim(), p[1].trim());
            try {
                Files.writeString(FILE, p[0].trim() + "=" + p[1].trim() + "\n",
                        StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } catch (IOException e) { return "Learned, but could not save it."; }
            return "Thanks, I learned that.";
        }
        Set<String> query = tokens(text);
        String best = "Sorry, I don't know that yet. You can teach me.";
        double bestScore = 0.3; // minimum similarity
        for (var e : faq.entrySet()) {
            Set<String> key = tokens(e.getKey());
            long common = query.stream().filter(key::contains).count();
            double score = common == 0 ? 0 : (double) common / Math.min(query.size(), key.size());
            if (score > bestScore) { bestScore = score; best = e.getValue(); }
        }
        return best;
    }

    static void load() {
        if (!Files.exists(FILE)) return;
        try {
            for (String line : Files.readAllLines(FILE)) {
                String[] p = line.split("=", 2);
                if (p.length == 2) faq.put(p[0], p[1]);
            }
        } catch (IOException e) { System.out.println("Could not load FAQ file."); }
    }
}
