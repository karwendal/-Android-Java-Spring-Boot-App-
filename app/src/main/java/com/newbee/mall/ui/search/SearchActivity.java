package com.newbee.mall.ui.search;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.newbee.mall.R;
import com.newbee.mall.ui.product.list.ProductListActivity;
import com.newbee.mall.util.SearchHistoryUtil;

import java.util.List;

public class SearchActivity extends AppCompatActivity {

    private EditText etSearch;
    private TextView btnSearch;
    private LinearLayout layoutHistoryTags;
    private TextView tvEmptyHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        // 返回按钮
        findViewById(R.id.iv_back).setOnClickListener(v -> finish());

        etSearch = findViewById(R.id.et_search);
        btnSearch = findViewById(R.id.btn_search);
        layoutHistoryTags = findViewById(R.id.layout_history_tags);
        tvEmptyHistory = findViewById(R.id.tv_empty_history);

        // 自动弹出键盘
        etSearch.requestFocus();
        etSearch.post(() -> {
            android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager) getSystemService(
                    android.content.Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.showSoftInput(etSearch, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
            }
        });

        // 点击搜索
        btnSearch.setOnClickListener(v -> doSearch());
        // 键盘搜索键
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) {
                doSearch();
                return true;
            }
            return false;
        });

        // 清空历史
        findViewById(R.id.btn_clear_history).setOnClickListener(v -> {
            SearchHistoryUtil.clearHistory(this);
            refreshHistory();
        });

        // 加载历史搜索记录
        refreshHistory();
    }

    private android.widget.Toast mToast;

    private void doSearch() {
        String keyword = etSearch.getText().toString().trim();
        if (TextUtils.isEmpty(keyword)) {
            if (mToast != null)
                mToast.cancel();
            mToast = android.widget.Toast.makeText(this, "请输入搜索关键词", android.widget.Toast.LENGTH_SHORT);
            mToast.show();
            return;
        }
        // 保存搜索历史
        SearchHistoryUtil.addHistory(this, keyword);
        // 跳转到商品列表页
        ProductListActivity.start(this, keyword);
        finish();
    }

    /** 刷新历史搜索记录 */
    private void refreshHistory() {
        layoutHistoryTags.removeAllViews();
        List<String> history = SearchHistoryUtil.getHistory(this);

        if (history.isEmpty()) {
            tvEmptyHistory.setVisibility(View.VISIBLE);
            return;
        }
        tvEmptyHistory.setVisibility(View.GONE);

        // 每行最多3个标签
        LinearLayout currentRow = null;
        for (int i = 0; i < history.size(); i++) {
            if (i % 3 == 0) {
                currentRow = new LinearLayout(this);
                currentRow.setOrientation(LinearLayout.HORIZONTAL);
                currentRow.setLayoutParams(new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                layoutHistoryTags.addView(currentRow);
            }

            String keyword = history.get(i);
            TextView tag = new TextView(this);
            tag.setText(keyword);
            tag.setTextSize(13f);
            tag.setTextColor(0xFF666666);
            tag.setPadding(12, 6, 12, 6);
            tag.setBackgroundResource(R.drawable.bg_search_white);
            tag.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (i % 3 > 0) {
                ((LinearLayout.LayoutParams) tag.getLayoutParams()).leftMargin = 8;
            }

            // 点击历史关键词直接搜索
            tag.setOnClickListener(v -> {
                etSearch.setText(keyword);
                etSearch.setSelection(keyword.length());
                doSearch();
            });

            if (currentRow != null) {
                currentRow.addView(tag);
            }
        }
    }
}
