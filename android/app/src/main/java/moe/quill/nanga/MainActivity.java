package moe.quill.nanga;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.widget.FrameLayout;

import androidx.activity.ComponentActivity;
import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.SystemBarStyle;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.nio.charset.StandardCharsets;

import moe.quill.nativeui.BloodView;

/** Holds the Blood window. The app itself is in ../blood and ../../desktop. */
public final class MainActivity extends ComponentActivity {
    private BloodView view;
    private int serial = -1, lastX, lastAt;
    private float speed;

    @Override
    protected void onCreate(Bundle state) {
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT), SystemBarStyle.dark(Color.TRANSPARENT));
        super.onCreate(state);
        view = new BloodView(this, bytes -> {
            String word = new String(bytes, StandardCharsets.UTF_8);
            if (word.equals("leave")) moveTaskToBack(true);
            if (word.startsWith("open https://")) {
                try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(word.substring(5)))); }
                catch (ActivityNotFoundException none) { /* No browser. */ }
            }
        }, false) {
            @Override protected void swiped(int id, int phase, int dx, int at) { swipe(id, phase, dx, at); }
        };
        // The app reads this before anything else.
        say("HOME=" + getFilesDir() + "\nNANGA_CONFIG=" + getFilesDir() + "\nTMPDIR=" + getCacheDir()
                + "\nNANGA_PLUGIN=" + getApplicationInfo().nativeLibraryDir + "/libnanga_plugin.so");
        if (state == null) follow(getIntent());
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xFF0A0A0A);
        root.addView(view);
        // Keep the window clear of the bars, the notch and the keyboard.
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets edge = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            v.setPadding(edge.left, edge.top, edge.right, edge.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        setContentView(root);
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() { say("back"); }
        });
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        follow(intent);
    }

    /** Passes on the link that opened the app, if one did. */
    private void follow(Intent intent) {
        Uri link = intent.getData();
        if (Intent.ACTION_VIEW.equals(intent.getAction()) && link != null) say("link " + link);
    }

    /** Sends a swipe on in points, with how fast the finger is going. */
    private void swipe(int id, int phase, int dx, int at) {
        if (id != serial) { serial = id; lastX = dx; lastAt = at; speed = 0; }
        if (phase == 0) {
            if (at > lastAt) speed = (dx - lastX) / 16f * 1000 / (at - lastAt);
            lastX = dx;
            lastAt = at;
        } else if (at - lastAt > 50) {
            // The finger rested before it lifted. Where it lifts can jump back a little, so that never counts as speed.
            speed = 0;
        }
        say("swipe " + phase + " " + dx / 16f + " " + speed);
    }

    private void say(String word) { view.send(word.getBytes(StandardCharsets.UTF_8)); }
}
