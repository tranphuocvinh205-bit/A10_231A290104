package vn.edu.vhu.ltdd.a10gallery;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Adapter cho RecyclerView lưới ảnh.
 *
 * So với BaseAdapter của ListView (Lab A9):
 *   - ViewHolder là BẮT BUỘC (lớp AnhViewHolder), không còn chuyện quên tái sử dụng View.
 *   - Ba phương thức rõ ràng: onCreateViewHolder (tạo ô), onBindViewHolder (đổ dữ liệu),
 *     getItemCount (đếm).
 *   - Việc sắp xếp ô do LayoutManager lo, adapter không cần biết là danh sách hay lưới.
 */
public class AnhAdapter extends RecyclerView.Adapter<AnhAdapter.AnhViewHolder> {

    /** Giao diện callback để Activity xử lý sự kiện bấm — adapter không tự mở màn hình. */
    public interface OnAnhClickListener {
        void onAnhClick(int viTri);
    }

    /** NC4: callback khi người dùng bấm nút xóa trên ô. */
    public interface OnAnhXoaListener {
        void onAnhXoa(int viTri);
    }

    /** Tiền tố tên transition dùng chung với ViewerActivity cho NC3 (shared element). */
    public static final String TEN_CHUYEN_CANH = "anh_chuyen_";

    /** Hai kiểu ô: lưới đều (ảnh cao cố định) và lưới so le (ảnh cao theo tỉ lệ gốc) – NC2. */
    public static final int LOAI_LUOI_DEU = 0;
    public static final int LOAI_LUOI_SO_LE = 1;

    static class AnhViewHolder extends RecyclerView.ViewHolder {
        final ImageView imgAnh;
        final TextView tvChuThich;
        final View btnXoa;

        AnhViewHolder(@NonNull View itemView) {
            super(itemView);
            imgAnh = itemView.findViewById(R.id.imgAnh);
            tvChuThich = itemView.findViewById(R.id.tvChuThich);
            btnXoa = itemView.findViewById(R.id.btnXoa);
        }
    }

    private final List<Integer> dsAnh;
    private final List<String> chuThich;
    private final OnAnhClickListener listener;
    private final OnAnhXoaListener xoaListener;
    private boolean soLe = false;
    private int soLanTaoO = 0;

    public AnhAdapter(List<Integer> dsAnh, List<String> chuThich,
                      OnAnhClickListener listener, OnAnhXoaListener xoaListener) {
        this.dsAnh = dsAnh;
        this.chuThich = chuThich;
        this.listener = listener;
        this.xoaListener = xoaListener;
    }

    /** NC2: bật/tắt kiểu ô so le. Phải gọi notifyDataSetChanged() sau khi đổi vì viewType đổi. */
    public void setSoLe(boolean soLe) {
        this.soLe = soLe;
    }

    public boolean isSoLe() {
        return soLe;
    }

    /** Đếm số lần onCreateViewHolder thực sự chạy – phục vụ kịch bản 2 và câu hỏi phân tích 1. */
    public int getSoLanTaoO() {
        return soLanTaoO;
    }

    @Override
    public int getItemViewType(int position) {
        return soLe ? LOAI_LUOI_SO_LE : LOAI_LUOI_DEU;
    }

    /** Được gọi khi cần MỘT ô mới. Số lần gọi chỉ bằng số ô nhìn thấy (+ dự phòng), không phải số ảnh. */
    @NonNull
    @Override
    public AnhViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = (viewType == LOAI_LUOI_SO_LE) ? R.layout.item_anh_so_le : R.layout.item_anh;
        View v = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
        soLanTaoO++;
        Log.d(MainActivity.TAG, "onCreateViewHolder #" + soLanTaoO + " (viewType=" + viewType + ")");
        return new AnhViewHolder(v);
    }

    /** Được gọi mỗi khi một ô cần hiển thị dữ liệu của vị trí mới. Mọi việc gán dữ liệu nằm ở đây. */
    @Override
    public void onBindViewHolder(@NonNull AnhViewHolder holder, int position) {
        holder.imgAnh.setImageResource(dsAnh.get(position));
        holder.tvChuThich.setText(chuThich.get(position));
        // NC3: tên transition trùng với trang tương ứng bên ViewerActivity
        holder.imgAnh.setTransitionName(TEN_CHUYEN_CANH + position);

        // Bấm ô: KHÔNG dùng biến position đóng gói lúc bind — hỏi lại vị trí tại thời điểm chạm.
        holder.itemView.setOnClickListener(v -> {
            int viTri = holder.getBindingAdapterPosition();
            if (viTri == RecyclerView.NO_POSITION) {
                // Ô vừa bị gỡ khỏi RecyclerView (vd: đang có hiệu ứng xóa) → bỏ qua cú chạm
                Log.w(MainActivity.TAG, "Bỏ qua cú chạm vì ô đã bị gỡ (NO_POSITION)");
                return;
            }
            listener.onAnhClick(viTri);
        });

        // NC4: nút xóa trên ô – cũng phải kiểm tra NO_POSITION
        holder.btnXoa.setOnClickListener(v -> {
            int viTri = holder.getBindingAdapterPosition();
            if (viTri == RecyclerView.NO_POSITION) {
                return;
            }
            xoaListener.onAnhXoa(viTri);
        });

        Log.d(MainActivity.TAG, "onBindViewHolder vt=" + position + " [" + chuThich.get(position) + "]");
    }

    @Override
    public int getItemCount() {
        return dsAnh.size();
    }
}
