package com.newbee.mall.util;

import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;

public class ImageLoader {

    /**
     * 加载图片（自动处理URL前缀）
     */
    private static final RequestOptions DEFAULT_OPTIONS = new RequestOptions()
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .skipMemoryCache(false);

    public static void load(ImageView view, String url) {
        String fullUrl = getFullUrl(url);
        Glide.with(view.getContext())
                .load(fullUrl)
                .apply(DEFAULT_OPTIONS)
                .into(view);
    }

    public static void load(ImageView view, String url, int placeholderResId) {
        String fullUrl = getFullUrl(url);
        Glide.with(view.getContext())
                .load(fullUrl)
                .placeholder(placeholderResId)
                .apply(DEFAULT_OPTIONS)
                .into(view);
    }

    public static void loadRound(ImageView view, String url, int radiusDp) {
        String fullUrl = getFullUrl(url);
        Glide.with(view.getContext())
                .load(fullUrl)
                .apply(DEFAULT_OPTIONS.transform(new RoundedCorners(
                        (int) (radiusDp * view.getContext().getResources().getDisplayMetrics().density))))
                .into(view);
    }

    /**
     * 获取完整的URL（拼接前缀）
     * 实训要求：图片路径为相对路径时，拼接 IMG_BASE_URL
     */
    public static String getFullUrl(String url) {
        if (url == null || url.isEmpty()) {
            return "";
        }
        if (url.startsWith("http") || url.startsWith("android.resource")) {
            return url;
        }
        // 确保路径以 / 开头，避免 http://hostpath 的情况
        String base = Constants.IMG_BASE_URL;
        if (!base.endsWith("/") && !url.startsWith("/")) {
            return base + "/" + url;
        }
        return base + url;
    }
}
