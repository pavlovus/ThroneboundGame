package com.mygdx.darkknight.android;

import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import com.mygdx.darkknight.MainGame;

import java.util.Collections;

public class AndroidLauncher extends AndroidApplication {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AndroidApplicationConfiguration configuration = new AndroidApplicationConfiguration();
        configuration.useImmersiveMode = true;
        configuration.renderUnderCutout = true; // кнопки самі відступають від вирізу
        configuration.useAccelerometer = false;
        configuration.useCompass = false;
        configuration.useWakelock = true; // під час діалогу екран не має гаснути
        configuration.numSamples = 2;
        View view = initializeForView(new MainGame(), configuration);
        setContentView(view);
        disableEdgeGestures(view);
    }

    /** Стіки лежать біля країв екрана, де системний жест "назад" перехоплював би рух. */
    private static void disableEdgeGestures(View view) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return;
        view.addOnLayoutChangeListener((v, left, top, right, bottom, a, b, c, d) ->
            v.setSystemGestureExclusionRects(Collections.singletonList(new Rect(0, 0, right - left, bottom - top))));
    }
}
