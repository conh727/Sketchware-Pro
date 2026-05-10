package com.besome.sketch.design;

import android.app.Dialog;
import android.content.Context;
import android.view.KeyEvent;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.besome.sketch.tools.QuizBoard;

import mod.hey.studios.util.Helper;
import pro.sketchware.R;

public class BuildingDialog extends Dialog {

    private final TextView tvProgress;
    private final QuizBoard quizBoard;
    private boolean cancelOnBackPressed;

    public BuildingDialog(Context context) {
        super(context, R.style.progress);

        requestWindowFeature(Window.FEATURE_NO_TITLE);

        setCancelable(true);
        setCanceledOnTouchOutside(false);

        setContentView(R.layout.build_progress_msg_box);

        LinearLayout quizLayout = findViewById(R.id.layout_quiz);
        quizBoard = new QuizBoard(context);
        quizLayout.addView(quizBoard, 0);
        setTitle(Helper.getResString(R.string.common_message_progress));
        tvProgress = findViewById(R.id.tv_progress);
        tvProgress.setText(Helper.getResString(R.string.common_message_loading));

        setOnKeyListener((dialog, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_BACK
                    && event.getAction() == KeyEvent.ACTION_UP
                    && !event.isCanceled()) {
                if (!cancelOnBackPressed) {
                    cancel();
                }
                return true;
            }
            return false;
        });

        getWindow().getAttributes().windowAnimations = R.style.Animation_Design_BottomSheetDialog;
    }

    public void setProgress(String text) {
        tvProgress.setText(text);
    }

    public void setIsCancelableOnBackPressed(boolean cancelable) {
        cancelOnBackPressed = cancelable;
    }

    public boolean isCancelableOnBackPressed() {
        return cancelOnBackPressed;
    }

    @Override
    public void dismiss() {
        quizBoard.a();
        super.dismiss();
    }

}
