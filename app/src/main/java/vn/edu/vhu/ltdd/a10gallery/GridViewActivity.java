package vn.edu.vhu.ltdd.a10gallery;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.GridView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * NC1: dựng lại màn hình lưới 8 ảnh bằng GridView + BaseAdapter (kiểu Lab A9)
 * để so sánh trực tiếp với RecyclerView + GridLayoutManager.
 */
public class GridViewActivity extends AppCompatActivity {

    private static final String KEY_SO_COT = "key_so_cot_gv";

    private GridView gvAnh;
    private TextView tvSoCotGv;
    private int soCot = 3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_gridview);
        View root = findViewById(R.id.main);
        final int padL = root.getPaddingLeft();
        final int padT = root.getPaddingTop();
        final int padR = root.getPaddingRight();
        final int padB = root.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(padL + bars.left, padT + bars.top, padR + bars.right, padB + bars.bottom);
            return insets;
        });

        gvAnh = findViewById(R.id.gvAnh);
        tvSoCotGv = findViewById(R.id.tvSoCotGv);
        Button btnDoiCotGv = findViewById(R.id.btnDoiCotGv);

        if (savedInstanceState != null) {
            soCot = savedInstanceState.getInt(KEY_SO_COT, 3);
        }

        String[] chuThich = new String[MainActivity.ANH.length];
        for (int i = 0; i < chuThich.length; i++) {
            chuThich[i] = getString(R.string.anh_so, i + 1);
        }
        gvAnh.setAdapter(new AnhGridAdapter(this, MainActivity.ANH, chuThich));
        gvAnh.setNumColumns(soCot);
        tvSoCotGv.setText(getString(R.string.so_cot_gridview, soCot));

        // GridView cũng đổi được số cột lúc chạy, nhưng phải gọi setNumColumns + tự lo lại bố cục;
        // GridView không có LayoutManager, không có hiệu ứng thêm/xóa, không có lưới so le.
        btnDoiCotGv.setOnClickListener(v -> {
            soCot = (soCot == 4) ? 2 : soCot + 1;
            gvAnh.setNumColumns(soCot);
            tvSoCotGv.setText(getString(R.string.so_cot_gridview, soCot));
            Log.d(MainActivity.TAG, "GridView setNumColumns(" + soCot + ")");
        });

        gvAnh.setOnItemClickListener((parent, view, position, id) ->
                Toast.makeText(this,
                        getString(R.string.da_chon_gridview, getString(R.string.anh_so, position + 1)),
                        Toast.LENGTH_SHORT).show());

        Log.d(MainActivity.TAG, "GridViewActivity onCreate: GridView + BaseAdapter, soCot=" + soCot);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_SO_COT, soCot);
    }
}
