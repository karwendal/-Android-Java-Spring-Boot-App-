package com.newbee.mall.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.newbee.mall.R;

/**
 * 通用标题栏组件
 * 对应 SimpleHeader.vue
 */
public class SimpleToolbar extends FrameLayout {

    private ImageView ivBack;
    private TextView tvTitle;
    private ImageView ivMore;
    private View rootView;

    private OnBackClickListener onBackClickListener;

    public SimpleToolbar(Context context) {
        super(context);
        init(context);
    }

    public SimpleToolbar(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public SimpleToolbar(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        rootView = LayoutInflater.from(context).inflate(R.layout.view_simple_toolbar, this, true);
        ivBack = rootView.findViewById(R.id.iv_back);
        tvTitle = rootView.findViewById(R.id.tv_title);
        ivMore = rootView.findViewById(R.id.iv_more);

        ivBack.setOnClickListener(v -> {
            if (onBackClickListener != null) {
                onBackClickListener.onBackClick();
            }
        });
    }

    public void setTitle(String title) {
        tvTitle.setText(title);
    }

    public void hideBackButton() {
        ivBack.setVisibility(View.INVISIBLE);
    }

    public void setOnBackClickListener(OnBackClickListener listener) {
        this.onBackClickListener = listener;
    }

    public interface OnBackClickListener {
        void onBackClick();
    }
}
