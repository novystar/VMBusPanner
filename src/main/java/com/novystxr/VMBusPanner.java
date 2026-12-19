package com.novystxr;

import com.melloware.jintellitype.JIntellitype;
import me.mattco.Voicemeeter;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;

import static com.melloware.jintellitype.JIntellitypeConstants.MOD_ALT;
import static com.melloware.jintellitype.JIntellitypeConstants.MOD_CONTROL;
import static com.novystxr.VMBusPanner.StepType.*;

public class VMBusPanner {

    private static final String BUS = "0";
    private static final String PARAM_LEFT = "Bus[" + BUS + "].EQ.channel[0].trim";
    private static final String PARAM_RIGHT = "Bus[" + BUS + "].EQ.channel[1].trim";

    private static final float STEP_DB = 0.5f;
    private static final float MIN_DB = -24;

    private static JWindow window;
    private static JLabel label;

    enum StepType {
        RESET(() -> {
            setParams(0, 0);
        }),

        LEFT(() -> {
            Voicemeeter.areParametersDirty();
            float left = getLeft(); float right = getRight();

            if (left < 0) left = left + STEP_DB;
            else right = right - STEP_DB;

            setParams(left, right);
        }),

        RIGHT(() -> {
            Voicemeeter.areParametersDirty();
            float left = getLeft(); float right = getRight();

            if (right < 0) right = right + STEP_DB;
            else left = left - STEP_DB;

            setParams(left, right);
        });

        final Runnable onPress;

        StepType(Runnable onPress) {
            this.onPress = onPress;
        }
    }

    static void createTrayIcon() throws AWTException {
        SystemTray tray = SystemTray.getSystemTray();
        PopupMenu menu = new PopupMenu();

        MenuItem exit = new MenuItem("Exit");
        exit.addActionListener(e -> System.exit(0));
        menu.add(exit);

        Image image = Toolkit.getDefaultToolkit().getImage("icon.ico");
        TrayIcon icon = new TrayIcon(image, "VMBusPanner", menu);

        tray.add(icon);
    }

    static void createWindow() {
        SwingUtilities.invokeLater(() -> {
            window = new JWindow();

            window.setBackground(new Color(0,0,0,100));
            window.setAlwaysOnTop(true);

            window.setLocationRelativeTo(null);

            Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
            window.setSize(320, 100);
            window.setLocation(screen.width/2 - window.getWidth()/2, 50);

            label = new JLabel("", SwingConstants.CENTER);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setForeground(Color.WHITE);
            label.setFont(new Font("Comic Sans MS", Font.PLAIN, 30));

            window.add(label);

            window.setFocusableWindowState(false);
            window.setEnabled(false);
        });
    }

    static Timer OSDTimer;

    static void showToast(String text) {

        SwingUtilities.invokeLater(() -> {
            if (OSDTimer != null) {
                OSDTimer.stop();
            }

            label.setText("<html>"+text+"</html>");
            window.setVisible(true);

            OSDTimer = new Timer(3000, e -> window.setVisible(false));
            OSDTimer.setRepeats(false);
            OSDTimer.start();
        });
    }

    public static void main(String[] args) throws AWTException {
        JIntellitype intelliType = JIntellitype.getInstance();
        createWindow();

        intelliType.addHotKeyListener(id -> StepType.values()[id].onPress.run());

        intelliType.registerHotKey(RESET.ordinal(), MOD_CONTROL + MOD_ALT, KeyEvent.VK_UP);
        intelliType.registerHotKey(LEFT.ordinal(), MOD_CONTROL + MOD_ALT, KeyEvent.VK_LEFT);
        intelliType.registerHotKey(RIGHT.ordinal(), MOD_CONTROL + MOD_ALT, KeyEvent.VK_RIGHT);

        createTrayIcon();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            intelliType.cleanUp();
            Voicemeeter.logout();
        }));

        Voicemeeter.init(true);
        Voicemeeter.login();
        showToast("Voicemeeter<br>Connected");
    }

    static void setParams(float left, float right) {
        if (left > 0) left = 0;
        if (left < MIN_DB) left = MIN_DB;

        if (right > 0) right = 0;
        if (right < MIN_DB) right = MIN_DB;

        Voicemeeter.areParametersDirty();
        Voicemeeter.setParameterFloat(PARAM_LEFT, left);
        Voicemeeter.setParameterFloat(PARAM_RIGHT, right);

        String balance = (left == 0 && right == 0) ? "Center" : (left == 0) ? "Left" : "Right";
        showToast("Balance: " + balance + "<br>L: " + left + "db | R: " + right +"db");
    }

    static float getLeft() {
        return Voicemeeter.getParameterFloat(PARAM_LEFT);
    }

    static float getRight() {
        return Voicemeeter.getParameterFloat(PARAM_RIGHT);
    }
}
