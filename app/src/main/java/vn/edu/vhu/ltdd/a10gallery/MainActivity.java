package vn.edu.vhu.ltdd.a10gallery;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityOptionsCompat;
import androidx.core.graphics.Insets;
import androidx.core.util.Pair;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    /** TAG Logcat – thay 2201234567 bằng MSSV của bạn. */
    public static final String TAG = "A10_231A290104";

    public static final String EXTRA_VI_TRI = "extra_vi_tri";
    public static final String EXTRA_DS_ANH = "extra_ds_anh";
    public static final String EXTRA_DS_CHU_THICH = "extra_ds_chu_thich";

    private static final String KEY_SO_COT = "key_so_cot";
    private static final String KEY_SO_LE = "key_so_le";
    private static final String KEY_DS_GOC = "key_ds_goc";

    /** Danh sách ảnh gốc dùng chung cho cả hai màn hình (8 ảnh trong res/drawable). */
    public static final int[] ANH = {
            R.drawable.anh1, R.drawable.anh2, R.drawable.anh3, R.drawable.anh4,
            R.drawable.anh5, R.drawable.anh6, R.drawable.anh7, R.drawable.anh8,
    };

    /** Ba danh sách song song: tài nguyên ảnh – chú thích – vị trí gốc (0..7) trong ANH. */
    private final List<Integer> dsAnh = new ArrayList<>();
    private final List<String> chuThich = new ArrayList<>();
    private final List<Integer> dsGoc = new ArrayList<>();

    private RecyclerView rvAnh;
    private AnhAdapter adapter;
    private TextView tvTrangThai;
    private TextView tvTrong;
    private Button btnSoLe;

    private int soCot = 3;
    private boolean soLe = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        View root = findViewById(R.id.main);
        final int padL = root.getPaddingLeft();
        final int padT = root.getPaddingTop();
        final int padR = root.getPaddingRight();
        final int padB = root.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            // cộng vào padding gốc trong XML, chỉ tính một lần (không cộng dồn theo v.getPadding*())
            v.setPadding(padL + bars.left, padT + bars.top, padR + bars.right, padB + bars.bottom);
            return insets;
        });

        rvAnh = findViewById(R.id.rvAnh);
        tvTrangThai = findViewById(R.id.tvTrangThai);
        tvTrong = findViewById(R.id.tvTrong);
        btnSoLe = findViewById(R.id.btnSoLe);
        Button btnDoiCot = findViewById(R.id.btnDoiCot);
        Button btnGridView = findViewById(R.id.btnGridView);

        int[] gocDaLuu = null;
        if (savedInstanceState != null) {
            soCot = savedInstanceState.getInt(KEY_SO_COT, 3);
            soLe = savedInstanceState.getBoolean(KEY_SO_LE, false);
            gocDaLuu = savedInstanceState.getIntArray(KEY_DS_GOC);
        }
        if (gocDaLuu != null) {
            // Tạo lại sau khi xoay màn hình: dựng lại đúng những ảnh chưa bị xóa
            for (int g : gocDaLuu) {
                themAnh(g, dsAnh.size());
            }
        } else {
            for (int i = 0; i < ANH.length; i++) {
                themAnh(i, dsAnh.size());
            }
        }

        adapter = new AnhAdapter(dsAnh, chuThich, this::moAnhLon, this::xoaAnh);
        rvAnh.setAdapter(adapter);
        apDungKieuLuoi();

        // Đổi số cột: 2 → 3 → 4 → 2 … chỉ đổi LayoutManager, adapter không phải sửa dòng nào
        btnDoiCot.setOnClickListener(v -> {
            soCot = (soCot == 4) ? 2 : soCot + 1;
            apDungKieuLuoi();
            Toast.makeText(this, getString(R.string.so_cot, soCot), Toast.LENGTH_SHORT).show();
        });

        // NC2: đổi qua lại lưới đều (GridLayoutManager) ↔ lưới so le (StaggeredGridLayoutManager)
        btnSoLe.setOnClickListener(v -> {
            soLe = !soLe;
            apDungKieuLuoi();
        });

        // NC1: mở màn hình GridView + BaseAdapter để so sánh
        btnGridView.setOnClickListener(v -> startActivity(new Intent(this, GridViewActivity.class)));

        Log.d(TAG, "MainActivity onCreate: savedInstanceState=" + (savedInstanceState != null)
                + ", soCot=" + soCot + ", soLe=" + soLe + ", soAnh=" + dsAnh.size());
    }

    /** Thêm ảnh gốc thứ gocIndex vào vị trí vt của danh sách hiển thị. */
    private void themAnh(int gocIndex, int vt) {
        if (gocIndex < 0 || gocIndex >= ANH.length) return;
        dsAnh.add(vt, ANH[gocIndex]);
        chuThich.add(vt, getString(R.string.anh_so, gocIndex + 1));
        dsGoc.add(vt, gocIndex);
    }

    /**
     * Điểm mấu chốt của RecyclerView: đổi cách sắp xếp chỉ cần đổi LayoutManager.
     *   GridLayoutManager(this, n)                  → lưới n cột đều nhau
     *   StaggeredGridLayoutManager(n, VERTICAL)     → lưới n cột so le (NC2)
     * Adapter không phải biết gì về cách sắp xếp.
     */
    private void apDungKieuLuoi() {
        boolean doiKieuO = adapter.isSoLe() != soLe;
        if (doiKieuO) {
            adapter.setSoLe(soLe);
        }
        RecyclerView.LayoutManager lm = rvAnh.getLayoutManager();
        if (soLe) {
            if (lm instanceof StaggeredGridLayoutManager) {
                ((StaggeredGridLayoutManager) lm).setSpanCount(soCot);
            } else {
                rvAnh.setLayoutManager(new StaggeredGridLayoutManager(soCot, StaggeredGridLayoutManager.VERTICAL));
            }
            Log.d(TAG, "LayoutManager = StaggeredGridLayoutManager(" + soCot + ", VERTICAL)");
        } else {
            if (lm instanceof GridLayoutManager) {
                ((GridLayoutManager) lm).setSpanCount(soCot);
            } else {
                rvAnh.setLayoutManager(new GridLayoutManager(this, soCot));
            }
            Log.d(TAG, "LayoutManager = GridLayoutManager(" + soCot + ")");
        }
        if (doiKieuO) {
            // Đổi viewType của ô (đều ↔ so le) nên phải báo adapter vẽ lại toàn bộ
            adapter.notifyDataSetChanged();
        }
        tvTrangThai.setText(soLe
                ? getString(R.string.trang_thai_so_le, soCot)
                : getString(R.string.so_cot, soCot));
        btnSoLe.setText(soLe ? R.string.luoi_deu : R.string.luoi_so_le);
        capNhatTrangThaiTrong();
        Log.d(TAG, "apDungKieuLuoi: " + soCot + " cột, soLe=" + soLe
                + ", soLanTaoO=" + adapter.getSoLanTaoO());
    }

    /** Callback từ adapter khi người dùng chạm vào một ô ảnh (qua interface OnAnhClickListener). */
    private void moAnhLon(int viTri) {
        Log.d(TAG, "onAnhClick: viTri=" + viTri + " [" + chuThich.get(viTri) + "] → mở ViewerActivity");

        Intent intent = new Intent(this, ViewerActivity.class);
        intent.putExtra(EXTRA_VI_TRI, viTri);
        int[] mangAnh = new int[dsAnh.size()];
        for (int i = 0; i < dsAnh.size(); i++) {
            mangAnh[i] = dsAnh.get(i);
        }
        intent.putExtra(EXTRA_DS_ANH, mangAnh);
        intent.putExtra(EXTRA_DS_CHU_THICH, chuThich.toArray(new String[0]));

        // NC3: ảnh bay từ lưới sang màn hình lớn – hai bên dùng chung tên transition
        RecyclerView.ViewHolder vh = rvAnh.findViewHolderForAdapterPosition(viTri);
        if (vh instanceof AnhAdapter.AnhViewHolder) {
            View anhBay = ((AnhAdapter.AnhViewHolder) vh).imgAnh;
            Pair<View, String> cap = Pair.create(anhBay, AnhAdapter.TEN_CHUYEN_CANH + viTri);
            ActivityOptionsCompat options = ActivityOptionsCompat.makeSceneTransitionAnimation(this, cap);
            startActivity(intent, options.toBundle());
        } else {
            startActivity(intent);
        }
    }

    /**
     * NC4: xóa ảnh bằng notifyItemRemoved(viTri) – RecyclerView chỉ vẽ lại phần thay đổi
     * và chạy hiệu ứng trượt; kèm Snackbar Hoàn tác dùng notifyItemInserted.
     */
    private void xoaAnh(int viTri) {
        if (viTri < 0 || viTri >= dsAnh.size()) return;

        dsAnh.remove(viTri);
        chuThich.remove(viTri);
        int goc = dsGoc.remove(viTri);
        adapter.notifyItemRemoved(viTri);
        capNhatTrangThaiTrong();
        Log.d(TAG, "notifyItemRemoved(" + viTri + ") – ảnh gốc #" + (goc + 1)
                + ", còn " + dsAnh.size() + "/" + ANH.length + " ảnh");

        final String ten = getString(R.string.anh_so, goc + 1);
        Snackbar.make(rvAnh, getString(R.string.da_xoa, ten), Snackbar.LENGTH_LONG)
                .setAction(R.string.hoan_tac, v -> {
                    int vtChen = Math.min(viTri, dsAnh.size());
                    themAnh(goc, vtChen);
                    adapter.notifyItemInserted(vtChen);
                    capNhatTrangThaiTrong();
                    rvAnh.smoothScrollToPosition(vtChen);
                    Toast.makeText(this, getString(R.string.da_khoi_phuc, ten), Toast.LENGTH_SHORT).show();
                    Log.d(TAG, "notifyItemInserted(" + vtChen + ") – hoàn tác xóa " + ten);
                })
                .show();
    }

    private void capNhatTrangThaiTrong() {
        tvTrong.setVisibility(dsAnh.isEmpty() ? View.VISIBLE : View.GONE);
        rvAnh.setVisibility(dsAnh.isEmpty() ? View.GONE : View.VISIBLE);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_SO_COT, soCot);
        outState.putBoolean(KEY_SO_LE, soLe);
        int[] mangGoc = new int[dsGoc.size()];
        for (int i = 0; i < mangGoc.length; i++) {
            mangGoc[i] = dsGoc.get(i);
        }
        outState.putIntArray(KEY_DS_GOC, mangGoc);
        Log.d(TAG, "MainActivity onSaveInstanceState: soCot=" + soCot + ", soLe=" + soLe
                + ", soAnh=" + dsAnh.size());
    }
}
