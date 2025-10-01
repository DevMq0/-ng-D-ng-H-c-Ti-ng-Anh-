package com.example.apphoctienganh;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.core.view.GravityCompat;
import com.google.android.material.navigation.NavigationView;
import com.example.apphoctienganh.taikhoan.LoginActivity;
import com.example.apphoctienganh.taikhoan.ThongTinTaikhoanActivity;
import com.example.apphoctienganh.taikhoan.RankingActivity;
import com.example.apphoctienganh.hoctuvung.HocTuVungTestActivity;
import com.example.apphoctienganh.tracnghiem.TracNghiemTestActivity;
import com.example.apphoctienganh.sapxepcau.SapXepCauTestActivity;
import com.example.apphoctienganh.luyennghe.LuyenNgheTestActivity;
import com.example.apphoctienganh.dienkhuyet.FillBlanksTestActivity;
import com.example.apphoctienganh.admin.AdminActivity; // Thêm import cho AdminActivity
import com.example.apphoctienganh.admin.AdminAuthManager;
import com.example.apphoctienganh.admin.AdminLoginActivity;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private SharedPreferences sharedPreferences;
    private DrawerLayout drawerLayout;

    // Menu LinearLayouts
    private LinearLayout menuHocTuVung;
    private LinearLayout menuTracNghiem;
    private LinearLayout menuSapXepCau;
    private LinearLayout menuLuyenNghe;
    private LinearLayout menuDienKhuyet;
    private LinearLayout menuXepHang;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            Log.d(TAG, "Starting MainActivity onCreate");

            // Kiểm tra trạng thái đăng nhập trước khi hiển thị MainActivity
            if (!isUserLoggedIn()) {
                Log.d(TAG, "User not logged in, redirecting to LoginActivity");
                redirectToLogin();
                return;
            }

            Log.d(TAG, "User is logged in, proceeding with MainActivity setup");
            setContentView(R.layout.activity_main);
            Log.d(TAG, "setContentView completed successfully");

            // Khởi tạo SharedPreferences
            sharedPreferences = getSharedPreferences("LoginPrefs", MODE_PRIVATE);

            // Khởi tạo views
            initViews();

            // Thiết lập toolbar
            setupToolbar();

            // Thiết lập navigation drawer
            setupNavigationDrawer();

            // Thiết lập các sự kiện click cho menu
            setupMenuClickListeners();

            Log.d(TAG, "MainActivity onCreate completed successfully");
            Toast.makeText(this, "MainActivity loaded successfully", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate: " + e.getMessage(), e);
            Toast.makeText(this, "Có lỗi xảy ra khi khởi tạo màn hình chính: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private boolean isUserLoggedIn() {
        try {
            SharedPreferences loginPrefs = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
            boolean loggedIn = loginPrefs.getBoolean("isLoggedIn", false);
            long loginTime = loginPrefs.getLong("loginTime", 0);
            long currentTime = System.currentTimeMillis();

            // Token hết hạn sau 30 ngày
            long tokenExpiry = 30 * 24 * 60 * 60 * 1000L; // 30 days in milliseconds

            if (loggedIn && (currentTime - loginTime) < tokenExpiry) {
                Log.d(TAG, "User login session is valid");
                return true;
            } else if (loggedIn) {
                // Token hết hạn, xóa thông tin đăng nhập
                Log.d(TAG, "User login session expired, clearing login data");
                SharedPreferences.Editor editor = loginPrefs.edit();
                editor.clear();
                editor.apply();
            }

            return false;
        } catch (Exception e) {
            Log.e(TAG, "Error checking login status: " + e.getMessage(), e);
            return false;
        }
    }

    private void redirectToLogin() {
        try {
            Intent intent = new Intent(MainActivity.this, com.example.apphoctienganh.taikhoan.LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Log.e(TAG, "Error redirecting to login: " + e.getMessage(), e);
            finishAffinity(); // Đóng app nếu không thể chuyển đến login
        }
    }

    private void initViews() {
        try {
            Log.d(TAG, "Starting initViews");
            drawerLayout = findViewById(R.id.drawer_layout);
            Log.d(TAG, "drawerLayout: " + (drawerLayout != null ? "OK" : "NULL"));

            // Khởi tạo các menu LinearLayouts
            menuHocTuVung = findViewById(R.id.menuHocTuVung);
            menuTracNghiem = findViewById(R.id.menuTracNghiem);
            menuSapXepCau = findViewById(R.id.menuSapXepCau);
            menuLuyenNghe = findViewById(R.id.menuLuyenNghe);
            menuDienKhuyet = findViewById(R.id.menuDienKhuyet);
            menuXepHang = findViewById(R.id.menuXepHang);

            // Debug log cho từng view
            Log.d(TAG, "menuHocTuVung: " + (menuHocTuVung != null ? "OK" : "NULL"));
            Log.d(TAG, "menuTracNghiem: " + (menuTracNghiem != null ? "OK" : "NULL"));
            Log.d(TAG, "menuSapXepCau: " + (menuSapXepCau != null ? "OK" : "NULL"));
            Log.d(TAG, "menuLuyenNghe: " + (menuLuyenNghe != null ? "OK" : "NULL"));
            Log.d(TAG, "menuDienKhuyet: " + (menuDienKhuyet != null ? "OK" : "NULL"));
            Log.d(TAG, "menuXepHang: " + (menuXepHang != null ? "OK" : "NULL"));

            Log.d(TAG, "initViews completed successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error in initViews: " + e.getMessage(), e);
            throw e;
        }
    }

    private void setupToolbar() {
        try {
            Log.d(TAG, "Setting up toolbar");
            Toolbar toolbar = findViewById(R.id.toolbar);
            if (toolbar != null) {
                setSupportActionBar(toolbar);
                Log.d(TAG, "Toolbar set successfully");

                // Thêm nút hamburger để mở drawer
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                    // Sử dụng icon mặc định thay vì custom để tránh lỗi
                    getSupportActionBar().setHomeAsUpIndicator(android.R.drawable.ic_menu_sort_by_size);
                    Log.d(TAG, "Hamburger menu icon set");
                }
            } else {
                Log.e(TAG, "Toolbar is null");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in setupToolbar: " + e.getMessage(), e);
        }
    }

    private void setupNavigationDrawer() {
        try {
            Log.d(TAG, "Setting up navigation drawer");
            NavigationView navigationView = findViewById(R.id.nav_view);
            if (navigationView != null) {
                Log.d(TAG, "NavigationView found");

                // Kiểm tra và ẩn/hiện menu Admin dựa trên trạng thái đăng nhập admin
                Menu navMenu = navigationView.getMenu();
                MenuItem adminMenuItem = navMenu.findItem(R.id.nav_admin);
                if (adminMenuItem != null) {
                    adminMenuItem.setVisible(true); // Luôn hiển thị menu Admin
                }

                navigationView.setNavigationItemSelectedListener(menuItem -> {
                    int itemId = menuItem.getItemId();
                    Log.d(TAG, "Navigation item selected: " + itemId);

                    if (itemId == R.id.nav_logout) {
                        showLogoutDialog();
                        drawerLayout.closeDrawer(GravityCompat.START);
                        return true;
                    } else if (itemId == R.id.nav_home) {
                        drawerLayout.closeDrawer(GravityCompat.START);
                        return true;
                    } else if (itemId == R.id.nav_profile) {
                        navigateToProfile();
                        drawerLayout.closeDrawer(GravityCompat.START);
                        return true;
                    } else if (itemId == R.id.nav_achievements) {
                        navigateToAchievements();
                        drawerLayout.closeDrawer(GravityCompat.START);
                        return true;
                    } else if (itemId == R.id.nav_admin) {
                        // Thêm xử lý cho nút Admin
                        navigateToAdmin();
                        drawerLayout.closeDrawer(GravityCompat.START);
                        return true;
                    }

                    drawerLayout.closeDrawer(GravityCompat.START);
                    return false;
                });
            } else {
                Log.e(TAG, "NavigationView is null");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in setupNavigationDrawer: " + e.getMessage(), e);
        }
    }

    private void setupMenuClickListeners() {
        try {
            Log.d(TAG, "Setting up menu click listeners");

            // Học từ vựng - Sửa để hoạt động ngay lập tức
            if (menuHocTuVung != null) {
                menuHocTuVung.setOnClickListener(v -> {
                    Log.d(TAG, "menuHocTuVung clicked");
                    Toast.makeText(MainActivity.this, "Đang mở Học từ vựng...", Toast.LENGTH_SHORT).show();
                    navigateToHocTuVung();
                });
                Log.d(TAG, "menuHocTuVung click listener set successfully");
            } else {
                Log.e(TAG, "menuHocTuVung is null - ID not found in layout");
            }

            // Trắc nghiệm
            if (menuTracNghiem != null) {
                menuTracNghiem.setOnClickListener(v -> {
                    Log.d(TAG, "menuTracNghiem clicked");
                    Toast.makeText(MainActivity.this, "Đang mở Trắc nghiệm...", Toast.LENGTH_SHORT).show();
                    navigateToTracNghiem();
                });
                Log.d(TAG, "menuTracNghiem click listener set successfully");
            } else {
                Log.e(TAG, "menuTracNghiem is null");
            }

            // Sắp xếp câu
            if (menuSapXepCau != null) {
                menuSapXepCau.setOnClickListener(v -> {
                    Log.d(TAG, "menuSapXepCau clicked");
                    Toast.makeText(MainActivity.this, "Đang mở Sắp xếp câu...", Toast.LENGTH_SHORT).show();
                    navigateToSapXepCau();
                });
                Log.d(TAG, "menuSapXepCau click listener set successfully");
            } else {
                Log.e(TAG, "menuSapXepCau is null");
            }

            // Luyện nghe
            if (menuLuyenNghe != null) {
                menuLuyenNghe.setOnClickListener(v -> {
                    Log.d(TAG, "menuLuyenNghe clicked");
                    Toast.makeText(MainActivity.this, "Đang mở Luyện nghe...", Toast.LENGTH_SHORT).show();
                    navigateToLuyenNghe();
                });
                Log.d(TAG, "menuLuyenNghe click listener set successfully");
            } else {
                Log.e(TAG, "menuLuyenNghe is null");
            }

            // Điền khuyết - Sửa để hoạt động ngay lập tức
            if (menuDienKhuyet != null) {
                menuDienKhuyet.setOnClickListener(v -> {
                    Log.d(TAG, "menuDienKhuyet clicked");
                    Toast.makeText(MainActivity.this, "Đang mở Điền khuyết...", Toast.LENGTH_SHORT).show();
                    navigateToDienKhuyet();
                });
                Log.d(TAG, "menuDienKhuyet click listener set successfully");
            } else {
                Log.e(TAG, "menuDienKhuyet is null");
            }

            // Xếp hạng
            if (menuXepHang != null) {
                menuXepHang.setOnClickListener(v -> {
                    Log.d(TAG, "menuXepHang clicked");
                    Toast.makeText(MainActivity.this, "Đang mở Xếp hạng...", Toast.LENGTH_SHORT).show();
                    navigateToXepHang();
                });
                Log.d(TAG, "menuXepHang click listener set successfully");
            } else {
                Log.e(TAG, "menuXepHang is null");
            }

            Log.d(TAG, "All menu click listeners setup completed");

        } catch (Exception e) {
            Log.e(TAG, "Error in setupMenuClickListeners: " + e.getMessage(), e);
            Toast.makeText(this, "Lỗi khi thiết lập menu: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    // Các phương thức navigation với Test Activities để tránh crash
    private void navigateToHocTuVung() {
        try {
            Log.d(TAG, "Attempting to navigate to HocTuVungActivity");
            Toast.makeText(this, "Đang chuyển đến Học từ vựng...", Toast.LENGTH_SHORT).show();
            // Thay đổi để gọi Activity chính
            Intent intent = new Intent(MainActivity.this, com.example.apphoctienganh.hoctuvung.HocTuVungActivity.class);
            startActivity(intent);
            Log.d(TAG, "Navigation to HocTuVungActivity successful");
        } catch (Exception e) {
            Log.e(TAG, "Error navigating to HocTuVungActivity: " + e.getMessage(), e);
            // Fallback to TestActivity if main activity not found
            try {
                Intent intent = new Intent(MainActivity.this, HocTuVungTestActivity.class);
                startActivity(intent);
            } catch (Exception ex) {
                Toast.makeText(this, "Lỗi khi mở màn hình học từ vựng: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void navigateToTracNghiem() {
        try {
            Log.d(TAG, "Attempting to navigate to TracNghiemTestActivity");
            Toast.makeText(this, "Đang chuyển đến Trắc nghiệm...", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, TracNghiemTestActivity.class);
            startActivity(intent);
            Log.d(TAG, "Navigation to TracNghiemTestActivity successful");
        } catch (Exception e) {
            Log.e(TAG, "Error navigating to TracNghiemTestActivity: " + e.getMessage(), e);
            Toast.makeText(this, "Lỗi khi mở màn hình trắc nghiệm: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void navigateToSapXepCau() {
        try {
            Log.d(TAG, "Attempting to navigate to SapXepCauTestActivity");
            Toast.makeText(this, "Đang chuyển đến Sắp xếp câu...", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, SapXepCauTestActivity.class);
            startActivity(intent);
            Log.d(TAG, "Navigation to SapXepCauTestActivity successful");
        } catch (Exception e) {
            Log.e(TAG, "Error navigating to SapXepCauTestActivity: " + e.getMessage(), e);
            Toast.makeText(this, "Lỗi khi mở màn hình sắp xếp câu: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void navigateToLuyenNghe() {
        try {
            Log.d(TAG, "Attempting to navigate to LuyenNgheTestActivity");
            Toast.makeText(this, "Đang chuyển đến Luyện nghe...", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, LuyenNgheTestActivity.class);
            startActivity(intent);
            Log.d(TAG, "Navigation to LuyenNgheTestActivity successful");
        } catch (Exception e) {
            Log.e(TAG, "Error navigating to LuyenNgheTestActivity: " + e.getMessage(), e);
            Toast.makeText(this, "Lỗi khi mở màn hình luyện nghe: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void navigateToDienKhuyet() {
        try {
            Log.d(TAG, "Attempting to navigate to DienKhuyetActivity");
            Toast.makeText(this, "Đang chuyển đến Điền khuyết...", Toast.LENGTH_SHORT).show();
            // Thay đổi để gọi Activity chính thay vì TestActivity
            Intent intent = new Intent(MainActivity.this, com.example.apphoctienganh.dienkhuyet.DienKhuyetActivity.class);
            startActivity(intent);
            Log.d(TAG, "Navigation to DienKhuyetActivity successful");
        } catch (Exception e) {
            Log.e(TAG, "Error navigating to DienKhuyetActivity: " + e.getMessage(), e);
            // Nếu không tìm thấy Activity chính, thử TestActivity
            try {
                Intent intent = new Intent(MainActivity.this, FillBlanksTestActivity.class);
                startActivity(intent);
            } catch (Exception ex) {
                Toast.makeText(this, "Lỗi khi mở màn hình điền khuyết: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void navigateToXepHang() {
        try {
            Log.d(TAG, "Attempting to navigate to RankingActivity");
            Toast.makeText(this, "Đang chuyển đến Xếp hạng...", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, RankingActivity.class);
            startActivity(intent);
            Log.d(TAG, "Navigation to RankingActivity successful");
        } catch (Exception e) {
            Log.e(TAG, "Error navigating to RankingActivity: " + e.getMessage(), e);
            Toast.makeText(this, "Lỗi khi mở màn hình xếp hạng: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    // Các phương thức navigation cho drawer menu
    private void navigateToProfile() {
        try {
            Toast.makeText(this, "Đang chuyển đến Thông tin tài khoản...", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, ThongTinTaikhoanActivity.class);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi khi mở thông tin tài khoản: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private void navigateToAchievements() {
        try {
            Toast.makeText(this, "Đang chuyển đến Bảng xếp hạng...", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, RankingActivity.class);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi khi mở bảng xếp hạng: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    // Thêm phương thức navigation cho Admin với xác thực
    private void navigateToAdmin() {
        try {
            Log.d(TAG, "Attempting to navigate to Admin");

            // Kiểm tra xem có phải admin đã đăng nhập không
            AdminAuthManager authManager = AdminAuthManager.getInstance(this);
            if (authManager.isAdminLoggedIn()) {
                // Admin đã đăng nhập, chuyển thẳng đến AdminActivity
                Toast.makeText(this, "🛠️ Đang mở Giao diện Admin...", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(MainActivity.this, AdminActivity.class);
                startActivity(intent);
            } else {
                // Chưa đăng nhập admin, chuyển đến màn hình đăng nhập admin
                Toast.makeText(this, "🔐 Chuyển đến đăng nhập Admin...", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(MainActivity.this, AdminLoginActivity.class);
                startActivity(intent);
            }

            Log.d(TAG, "Navigation to Admin successful");
        } catch (Exception e) {
            Log.e(TAG, "Error navigating to Admin: " + e.getMessage(), e);
            Toast.makeText(this, "❌ Lỗi khi mở giao diện Admin: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        try {
            getMenuInflater().inflate(R.menu.main, menu);

            // Luôn hiển thị menu Admin để người dùng có thể truy cập đăng nhập
            // Menu Admin sẽ tự động điều hướng đến màn hình đăng nhập nếu chưa đăng nhập
            MenuItem adminMenuItem = menu.findItem(R.id.action_admin);
            if (adminMenuItem != null) {
                adminMenuItem.setVisible(true); // Luôn hiển thị menu Admin
            }

            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error creating options menu: " + e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            // Mở drawer khi click vào hamburger menu
            if (drawerLayout != null) {
                drawerLayout.openDrawer(GravityCompat.START);
            }
            return true;
        } else if (item.getItemId() == R.id.action_logout) {
            showLogoutDialog();
            return true;
        } else if (item.getItemId() == R.id.action_admin) {
            // Thêm xử lý cho nút Admin
            navigateToAdmin();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showLogoutDialog() {
        try {
            new AlertDialog.Builder(this)
                    .setTitle("Đăng xuất")
                    .setMessage("Bạn có chắc chắn muốn đăng xuất không?")
                    .setPositiveButton("Đăng xuất", (dialog, which) -> {
                        logout();
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        } catch (Exception e) {
            Log.e(TAG, "Error showing logout dialog: " + e.getMessage(), e);
        }
    }

    private void logout() {
        try {
            // Xóa thông tin đăng nhập
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.clear();
            editor.apply();

            // Chuyển về màn hình đăng nhập
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Log.e(TAG, "Error in logout: " + e.getMessage(), e);
        }
    }


    @Override
    public boolean onSupportNavigateUp() {
        if (drawerLayout != null) {
            drawerLayout.openDrawer(GravityCompat.START);
        }
        return true;
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
