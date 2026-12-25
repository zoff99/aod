package com.zoffcc.applications.aod;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.format.DateUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import java.util.List;

/**
 * Fills the list of Threema chats on the settings screen: one line per chat
 * with its color, its number and the time of its last message. A tap on a
 * line opens the color picker.
 */
final class ThreemaChatList
{
    private ThreemaChatList()
    {
        // only static methods
    }

    /** Shows the current chats. The list is hidden while the quirk is off. */
    static void refresh(Activity activity, Runnable afterColorChange)
    {
        View box = activity.findViewById(R.id.box_threema_chats);
        LinearLayout list = activity.findViewById(R.id.list_threema_chats);
        TextView empty = activity.findViewById(R.id.txt_threema_empty);

        list.removeAllViews();
        if (!ThreemaColors.enabled(activity))
        {
            box.setVisibility(View.GONE);
            return;
        }
        box.setVisibility(View.VISIBLE);

        List<ThreemaColors.Chat> chats = ThreemaColors.chats(activity);
        for (ThreemaColors.Chat chat : chats)
        {
            list.addView(createLine(activity, chat, afterColorChange));
        }
        if (chats.isEmpty())
        {
            empty.setVisibility(View.VISIBLE);
        }
        else
        {
            empty.setVisibility(View.GONE);
        }
    }

    private static View createLine(Activity activity, ThreemaColors.Chat chat,
                                   Runnable afterColorChange)
    {
        String number = ThreemaChat.numberIn(chat.name);
        String time = activity.getString(R.string.threema_chat_old);
        if (chat.time > 0L)
        {
            time = DateUtils.formatDateTime(activity, chat.time, DateUtils.FORMAT_SHOW_DATE
                    | DateUtils.FORMAT_SHOW_TIME | DateUtils.FORMAT_ABBREV_ALL);
        }

        TextView line = new TextView(activity);
        line.setText(activity.getString(R.string.threema_chat_line, number, time));
        line.setTextSize(17);
        line.setTextColor(ContextCompat.getColor(activity, R.color.hc_text));
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.setMinHeight(dp(activity, 56));
        line.setPadding(0, dp(activity, 6), 0, dp(activity, 6));
        line.setCompoundDrawablePadding(dp(activity, 14));
        line.setCompoundDrawablesRelativeWithIntrinsicBounds(
                createCircle(activity, chat.color), null, null, null);
        line.setOnClickListener(v -> pickColor(activity, chat.name, number, afterColorChange));
        return line;
    }

    /** A filled circle, or an empty one when the chat has no color yet. */
    private static GradientDrawable createCircle(Activity activity, int color)
    {
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setSize(dp(activity, 30), dp(activity, 30));
        circle.setColor(color);
        circle.setStroke(dp(activity, 2), ContextCompat.getColor(activity, R.color.hc_text_dim));
        return circle;
    }

    private static void pickColor(Activity activity, String name, String number,
                                  Runnable afterColorChange)
    {
        String title = activity.getString(R.string.threema_chat_dialog, number);
        ColorDialogs.show(activity, title, color ->
        {
            ThreemaColors.setColor(activity, name, color);
            refresh(activity, afterColorChange);
            afterColorChange.run();
        });
    }

    private static int dp(Activity activity, int value)
    {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                activity.getResources().getDisplayMetrics()));
    }
}
