
package com.bondhubazar.universalcard.bondhuuniversalcard;

// Android Context এবং Color
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

// Android Drawable
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;

// Android OS
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

// Android View
import android.view.View;
import android.view.ViewGroup;
import android.view.Gravity;

// Android Widgets
import android.widget.LinearLayout;
import android.widget.ImageView;
import android.widget.TextView;

// Network
import java.net.URL;
import java.net.HttpURLConnection;
import java.io.InputStream;

// Java Collections
import java.util.Map;
import java.util.HashMap;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// App Inventor Imports
import com.google.appinventor.components.annotations.DesignerComponent;
import com.google.appinventor.components.annotations.SimpleFunction;
import com.google.appinventor.components.annotations.SimpleEvent;
import com.google.appinventor.components.annotations.SimpleObject;
import com.google.appinventor.components.annotations.UsesPermissions;

import com.google.appinventor.components.common.ComponentCategory;

import com.google.appinventor.components.runtime.AndroidNonvisibleComponent;
import com.google.appinventor.components.runtime.AndroidViewComponent;
import com.google.appinventor.components.runtime.ComponentContainer;
import com.google.appinventor.components.runtime.EventDispatcher;
import com.google.appinventor.components.annotations.Extension;

@Extension
@DesignerComponent(
    version = 2,
    description = "Universal Card Design Extension for Bondhu Bazar",
    category = ComponentCategory.EXTENSION,
    nonVisible = true,
    iconName = ""
)

@SimpleObject(external = true)

@UsesPermissions(
    permissionNames = "android.permission.INTERNET"
)
public class BondhuUniversalCard extends AndroidNonvisibleComponent {

    private final Context context;

    // UI Thread Handler
    private final Handler mainHandler =
        new Handler(Looper.getMainLooper());

    // Image Download Thread
    private final ExecutorService executor =
        Executors.newFixedThreadPool(3);

    // তৈরি করা Card সংরক্ষণ
    private final Map<Integer, View> createdCards =
        new HashMap<>();

    // প্রতিটি View-এর Design Style সংরক্ষণ
    private final Map<View, CardStyle> styles =
        new WeakHashMap<>();

    // Card ID
    private int nextCardId = 1;


    // =========================================
    // Card Style Class
    // =========================================

    private static class CardStyle {

        int backgroundColor = Color.WHITE;
        int rippleColor = 0x22000000;
        int borderColor = Color.TRANSPARENT;

        float radius = 12;
        float elevation = 4;
        float borderWidth = 0;

        boolean rippleEnabled = true;
    }


    // =========================================
    // Constructor
    // =========================================

    public BondhuUniversalCard(ComponentContainer container) {

        super(container.$form());

        context = container.$context();
    }


    // =========================================
    // DP To Pixel
    // =========================================

    private int dp(float value) {

        return (int) (value *
            context.getResources()
            .getDisplayMetrics().density + 0.5f);
    }


    // =========================================
    // Get Or Create Style
    // =========================================

    private CardStyle getStyle(View view) {

        CardStyle style = styles.get(view);

        if (style == null) {

            style = new CardStyle();

            styles.put(view, style);
        }

        return style;
    }


    // =========================================
    // Apply All Card Effects
    // =========================================

    private void applyStyle(View view) {

        CardStyle style = getStyle(view);

        GradientDrawable shape = new GradientDrawable();

        shape.setColor(style.backgroundColor);

        shape.setCornerRadius(dp(style.radius));

        if (style.borderWidth > 0) {

            shape.setStroke(
                dp(style.borderWidth),
                style.borderColor
            );
        }

        if (Build.VERSION.SDK_INT >= 21 &&
            style.rippleEnabled) {

            GradientDrawable mask = new GradientDrawable();

            mask.setColor(Color.WHITE);

            mask.setCornerRadius(dp(style.radius));

            RippleDrawable ripple = new RippleDrawable(
                ColorStateList.valueOf(style.rippleColor),
                shape,
                mask
            );

            view.setBackground(ripple);

        } else {

            view.setBackground(shape);
        }

        if (Build.VERSION.SDK_INT >= 21) {

            view.setElevation(dp(style.elevation));
        }
    }


    // =========================================
    // Convert Existing View To Card
    // =========================================

    @SimpleFunction(
        description = "Convert an existing component into a Card"
    )

    public void ConvertViewToCard(
        AndroidViewComponent component,
        int backgroundColor,
        float cornerRadius,
        float elevation,
        int rippleColor,
        int borderColor,
        float borderWidth
    ) {

        if (component == null) return;

        final View view = component.getView();

        mainHandler.post(new Runnable() {

            @Override
            public void run() {

                CardStyle style = getStyle(view);

                style.backgroundColor = backgroundColor;
                style.radius = cornerRadius;
                style.elevation = elevation;
                style.rippleColor = rippleColor;
                style.borderColor = borderColor;
                style.borderWidth = borderWidth;

                style.rippleEnabled = true;

                applyStyle(view);
            }
        });
    }


    // =========================================
    // Create Custom Card
    // =========================================

    @SimpleFunction(
        description = "Create a custom Card with optional image, title and description"
    )

    public int CreateCustomCard(
        AndroidViewComponent parentComponent,
        String title,
        String description,
        String imageUrl,
        int imageHeight,
        float imageCornerRadius,
        int width,
        int height,
        float cornerRadius,
        float elevation,
        int backgroundColor,
        int rippleColor,
        int borderColor,
        float borderWidth,
        int padding,
        int textColor
    ) {

        if (parentComponent == null) return -1;

        View parentView = parentComponent.getView();

        if (!(parentView instanceof ViewGroup)) return -1;

        final ViewGroup parent = (ViewGroup) parentView;

        final int cardId = nextCardId++;

        final String finalTitle =
            title == null ? "" : title;

        final String finalDescription =
            description == null ? "" : description;

        final String finalImageUrl =
            imageUrl == null ? "" : imageUrl.trim();

        final int finalWidth = width;
        final int finalHeight = height;

        final int finalImageHeight = imageHeight;

        final float finalImageRadius = imageCornerRadius;

        final int finalPadding = padding;

        final int finalTextColor = textColor;

        final float finalRadius = cornerRadius;
        final float finalElevation = elevation;

        final int finalBackground = backgroundColor;
        final int finalRipple = rippleColor;

        final int finalBorder = borderColor;
        final float finalBorderWidth = borderWidth;


        // Main Thread-এ Card তৈরি
        mainHandler.post(new Runnable() {

            @Override
            public void run() {

                LinearLayout card = new LinearLayout(context);

                card.setOrientation(LinearLayout.VERTICAL);

                card.setGravity(Gravity.CENTER_VERTICAL);

                // Card Padding
                card.setPadding(
                    dp(finalPadding),
                    dp(finalPadding),
                    dp(finalPadding),
                    dp(finalPadding)
                );

                // Card Style
                CardStyle style = new CardStyle();

                style.backgroundColor = finalBackground;
                style.radius = finalRadius;
                style.elevation = finalElevation;

                style.rippleColor = finalRipple;

                style.borderColor = finalBorder;
                style.borderWidth = finalBorderWidth;

                style.rippleEnabled = true;

                styles.put(card, style);

                applyStyle(card);


                // =================================
                // Optional Image
                // =================================

                if (!finalImageUrl.isEmpty()) {

                    ImageView imageView = new ImageView(context);

                    imageView.setScaleType(
                        ImageView.ScaleType.CENTER_CROP
                    );

                    GradientDrawable imageShape =
                        new GradientDrawable();

                    imageShape.setColor(Color.TRANSPARENT);

                    imageShape.setCornerRadius(
                        dp(finalImageRadius)
                    );

                    imageView.setBackground(imageShape);

                    if (Build.VERSION.SDK_INT >= 21) {

                        imageView.setClipToOutline(true);
                    }

                    LinearLayout.LayoutParams imageParams =
                        new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            finalImageHeight > 0
                                ? dp(finalImageHeight)
                                : dp(120)
                        );

                    imageParams.bottomMargin = dp(8);

                    card.addView(imageView, imageParams);

                    // Image URL থেকে Background Thread-এ ছবি লোড
                    loadImage(
                        finalImageUrl,
                        imageView,
                        cardId
                    );
                }


                // =================================
                // Optional Title
                // =================================

                if (!finalTitle.isEmpty()) {

                    TextView titleView = new TextView(context);

                    titleView.setText(finalTitle);

                    titleView.setTextColor(finalTextColor);

                    titleView.setTextSize(16);

                    titleView.setTypeface(
                        null,
                        android.graphics.Typeface.BOLD
                    );

                    card.addView(
                        titleView,
                        new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        )
                    );
                }


                // =================================
                // Optional Description
                // =================================

                if (!finalDescription.isEmpty()) {

                    TextView descriptionView =
                        new TextView(context);

                    descriptionView.setText(finalDescription);

                    descriptionView.setTextColor(finalTextColor);

                    descriptionView.setTextSize(13);

                    LinearLayout.LayoutParams descParams =
                        new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        );

                    descParams.topMargin = dp(4);

                    card.addView(
                        descriptionView,
                        descParams
                    );
                }


                // =================================
                // Card Click Event
                // =================================

                card.setOnClickListener(
                    new View.OnClickListener() {

                        @Override
                        public void onClick(View view) {

                            CardClicked(cardId);
                        }
                    }
                );


                // =================================
                // Card Width And Height
                // =================================

                int cardWidth = convertDimension(finalWidth);

                int cardHeight = convertDimension(finalHeight);

                ViewGroup.LayoutParams params =
                    new ViewGroup.LayoutParams(
                        cardWidth,
                        cardHeight
                    );


                // Parent Arrangement-এ Card যোগ
                parent.addView(card, params);

                // Card ID এবং View সংরক্ষণ
                createdCards.put(cardId, card);
            }
        });

        return cardId;
    }


    // =========================================
    // Convert Dimension
    // =========================================

    private int convertDimension(int value) {

        if (value == -1) {

            return ViewGroup.LayoutParams.MATCH_PARENT;
        }

        if (value == -2) {

            return ViewGroup.LayoutParams.WRAP_CONTENT;
        }

        return dp(value);
    }


    // =========================================
    // Load Image In Background
    // =========================================

    private void loadImage(
        final String imageUrl,
        final ImageView imageView,
        final int cardId
    ) {

        executor.execute(new Runnable() {

            @Override
            public void run() {

                Bitmap bitmap = null;

                String errorMessage = "";

                HttpURLConnection connection = null;

                InputStream inputStream = null;

                try {

                    URL url = new URL(imageUrl);

                    connection =
                        (HttpURLConnection) url.openConnection();

                    connection.setConnectTimeout(15000);

                    connection.setReadTimeout(15000);

                    connection.setRequestMethod("GET");

                    connection.connect();

                    int responseCode =
                        connection.getResponseCode();

                    if (responseCode != 200) {

                        throw new Exception(
                            "HTTP Error: " + responseCode
                        );
                    }

                    inputStream = connection.getInputStream();

                    bitmap = BitmapFactory.decodeStream(inputStream);

                    if (bitmap == null) {

                        throw new Exception("Invalid Image");
                    }

                } catch (Exception e) {

                    errorMessage = e.getMessage();

                    if (errorMessage == null) {

                        errorMessage = "Image loading failed";
                    }

                } finally {

                    try {

                        if (inputStream != null) {
                            inputStream.close();
                        }

                    } catch (Exception ignored) {}

                    if (connection != null) {
                        connection.disconnect();
                    }
                }


                final Bitmap finalBitmap = bitmap;

                final String finalError = errorMessage;

                mainHandler.post(new Runnable() {

                    @Override
                    public void run() {

                        // Card সরানো হয়ে গেলে Image বসানো হবে না
                        View card = createdCards.get(cardId);

                        if (card == null ||
                            imageView.getParent() == null) {

                            if (finalBitmap != null) {
                                finalBitmap.recycle();
                            }

                            return;
                        }

                        if (finalBitmap != null) {

                            imageView.setImageBitmap(finalBitmap);

                            ImageLoaded(cardId);

                        } else {

                            ImageLoadFailed(
                                cardId,
                                finalError
                            );
                        }
                    }
                });
            }
        });
    }


    // =========================================
    // Set Card Background
    // =========================================

    @SimpleFunction
    public void SetCardBackground(
        AndroidViewComponent component,
        int color
    ) {

        if (component == null) return;

        View view = component.getView();

        mainHandler.post(() -> {

            getStyle(view).backgroundColor = color;

            applyStyle(view);
        });
    }


    // =========================================
    // Set Card Radius
    // =========================================

    @SimpleFunction
    public void SetCardRadius(
        AndroidViewComponent component,
        float radius
    ) {

        if (component == null) return;

        View view = component.getView();

        mainHandler.post(() -> {

            getStyle(view).radius = radius;

            applyStyle(view);
        });
    }


    // =========================================
    // Set Card Border
    // =========================================

    @SimpleFunction
    public void SetCardBorder(
        AndroidViewComponent component,
        int borderColor,
        float borderWidth
    ) {

        if (component == null) return;

        View view = component.getView();

        mainHandler.post(() -> {

            CardStyle style = getStyle(view);

            style.borderColor = borderColor;

            style.borderWidth = borderWidth;

            applyStyle(view);
        });
    }


    // =========================================
    // Set Ripple Effect
    // =========================================

    @SimpleFunction
    public void SetCardRipple(
        AndroidViewComponent component,
        int rippleColor,
        boolean enabled
    ) {

        if (component == null) return;

        View view = component.getView();

        mainHandler.post(() -> {

            CardStyle style = getStyle(view);

            style.rippleColor = rippleColor;

            style.rippleEnabled = enabled;

            applyStyle(view);
        });
    }


    // =========================================
    // Set Shadow
    // =========================================

    @SimpleFunction
    public void SetShadow(
        AndroidViewComponent component,
        float elevation
    ) {

        if (component == null) return;

        View view = component.getView();

        mainHandler.post(() -> {

            CardStyle style = getStyle(view);

            style.elevation = elevation;

            applyStyle(view);
        });
    }


    // =========================================
    // Remove Shadow
    // =========================================

    @SimpleFunction
    public void RemoveShadow(
        AndroidViewComponent component
    ) {

        SetShadow(component, 0);
    }


    // =========================================
    // Set Shadow Elevation
    // =========================================

    @SimpleFunction
    public void SetShadowElevation(
        AndroidViewComponent component,
        float elevation
    ) {

        SetShadow(component, elevation);
    }


    // =========================================
    // Show View
    // =========================================

    @SimpleFunction
    public void ShowView(
        AndroidViewComponent component
    ) {

        SetViewVisibility(component, "VISIBLE");
    }


    // =========================================
    // Hide View
    // =========================================

    @SimpleFunction
    public void HideView(
        AndroidViewComponent component
    ) {

        SetViewVisibility(component, "GONE");
    }


    // =========================================
    // Invisible View
    // =========================================

    @SimpleFunction
    public void RemoveViewVisibility(
        AndroidViewComponent component
    ) {

        SetViewVisibility(component, "INVISIBLE");
    }


    // =========================================
    // Set View Visibility
    // =========================================

    @SimpleFunction
    public void SetViewVisibility(
        AndroidViewComponent component,
        String visibility
    ) {

        if (component == null) return;

        View view = component.getView();

        mainHandler.post(() -> {

            applyVisibility(view, visibility);
        });
    }


    // =========================================
    // Set Created Card Visibility
    // =========================================

    @SimpleFunction
    public void SetCardVisibility(
        int cardId,
        String visibility
    ) {

        mainHandler.post(() -> {

            View card = createdCards.get(cardId);

            if (card != null) {

                applyVisibility(card, visibility);
            }
        });
    }


    // =========================================
    // Visibility Helper
    // =========================================

    private void applyVisibility(
        View view,
        String visibility
    ) {

        if (visibility == null) return;

        String value = visibility.trim().toUpperCase();

        if (value.equals("VISIBLE")) {

            view.setVisibility(View.VISIBLE);

        } else if (value.equals("INVISIBLE")) {

            view.setVisibility(View.INVISIBLE);

        } else if (value.equals("GONE")) {

            view.setVisibility(View.GONE);
        }
    }


    // =========================================
    // Remove Card
    // =========================================

    @SimpleFunction(
        description = "Remove a created Card using its Card ID"
    )

    public void RemoveCard(int cardId) {

        mainHandler.post(() -> {

            View card = createdCards.remove(cardId);

            if (card != null) {

                if (card.getParent() instanceof ViewGroup) {

                    ViewGroup parent =
                        (ViewGroup) card.getParent();

                    parent.removeView(card);
                }

                styles.remove(card);
            }
        });
    }


    // =========================================
    // Card Clicked Event
    // =========================================

    @SimpleEvent
    public void CardClicked(int cardId) {

        EventDispatcher.dispatchEvent(
            this,
            "CardClicked",
            cardId
        );
    }


    // =========================================
    // Image Loaded Event
    // =========================================

    @SimpleEvent
    public void ImageLoaded(int cardId) {

        EventDispatcher.dispatchEvent(
            this,
            "ImageLoaded",
            cardId
        );
    }


    // =========================================
    // Image Load Failed Event
    // =========================================

    @SimpleEvent
    public void ImageLoadFailed(
        int cardId,
        String error
    ) {

        EventDispatcher.dispatchEvent(
            this,
            "ImageLoadFailed",
            cardId,
            error
        );
    }
}
