package com.marwaeltayeb.souq.utils;

public class Constant {

    private Constant() {
        // Prevent instantiation
    }

    // ✅ Base URL for your backend server (update IP if your local server changes)
    public static final String LOCALHOST = "http://192.168.18.177:3000/";

    // ✅ Product Image Base URL
    public static final String PRODUCT_IMAGE_URL = LOCALHOST + "images/product_images/";

    // ✅ Common Constants
    public static final String PRODUCT = "product";
    public static final String ORDER = "order";
    public static final String PRODUCT_ID = "ProductId";
    public static final String PRODUCTID = "Product_id";
    public static final String CATEGORY = "Category";
    public static final String KEYWORD = "keyword";

    // ✅ Authentication Constants
    public static final String EMAIL = "email";
    public static final String OTP = "otp";

    // ✅ Permissions Request Codes
    public static final int READ_EXTERNAL_STORAGE_CODE = 200;
    public static final int CAMERA_PERMISSION_CODE = 400;
}
