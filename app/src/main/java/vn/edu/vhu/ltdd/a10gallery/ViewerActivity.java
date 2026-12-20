package vn.edu.vhu.ltdd.a10gallery;

import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewpager2.widget.ViewPager2;

/**
 * Màn hình xem ảnh lớn, vuốt ngang để chuyển ảnh.
 *
 * ViewPager2 là bản thay thế hiện đại cho widget Gallery (đã bỏ từ API 16)
 * và cho ViewPager đời đầu. Bên trong nó chính là một RecyclerView nằm ngang,
 * nên nó dùng luôn RecyclerView.Adapter — không phải học thêm API mới.
 */
public class ViewerActivity extends AppCompatActivity {

    private ViewPager2 pager;
    private TextView tvChiSo;
    private int[] dsAnh;
    private int viTriMo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_viewer);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        pager = findViewById(R.id.pager);
        tvChiSo = findViewById(R.id.tvChiSo);

        // Dữ liệu ảnh nhận qua Intent extras (không đọc biến static) nên khôi phục/xoay vẫn đúng
        dsAnh = getIntent().getIntArrayExtra(MainActivity.EXTRA_DS_ANH);
        if (dsAnh == null || dsAnh.length == 0) {
            dsAnh = MainActivity.ANH;
        }
        viTriMo = getIntent().getIntExtra(MainActivity.EXTRA_VI_TRI, 0);
        viTriMo = Math.max(0, Math.min(viTriMo, dsAnh.length - 1));

        pager.setAdapter(new AnhPagerAdapter(dsAnh, viTriMo));

        if (savedInstanceState == null) {
            // Lần mở đầu: nhảy thẳng tới ảnh người dùng đã bấm; false = không chạy hiệu ứng trượt
            pager.setCurrentItem(viTriMo, false);
            capNhatChiSo(viTriMo);
        } else {
            // Activity bị tạo lại (vd: xoay màn hình): KHÔNG gọi setCurrentItem.
            // ViewPager2 tự khôi phục trang đang xem từ SavedState của nó (xem log ở dưới).
            tvChiSo.setText(getString(R.string.chi_so, viTriMo + 1, dsAnh.length));
        }

        pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                capNhatChiSo(position);
                Log.d(MainActivity.TAG, "Viewer onPageSelected: trang " + (position + 1) + "/" + dsAnh.length);
            }
        });

        Log.d(MainActivity.TAG, "Viewer onCreate: savedInstanceState=" + (savedInstanceState != null)
                + ", viTriMo=" + viTriMo + ", pager.getCurrentItem()=" + pager.getCurrentItem());
    }

    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        // Đến đây ViewPager2 đã nhận lại state của nó (currentItem + state của RecyclerView bên trong)
        int trangKhoiPhuc = pager.getCurrentItem();
        capNhatChiSo(trangKhoiPhuc);
        Log.d(MainActivity.TAG, "Viewer onRestoreInstanceState: ViewPager2 tự khôi phục trang "
                + (trangKhoiPhuc + 1) + "/" + dsAnh.length);
    }

    private void capNhatChiSo(int viTri) {
        tvChiSo.setText(getString(R.string.chi_so, viTri + 1, dsAnh.length));
    }
}
