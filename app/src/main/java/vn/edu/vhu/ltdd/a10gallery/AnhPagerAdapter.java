package vn.edu.vhu.ltdd.a10gallery;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

/**
 * Adapter cho ViewPager2 — mỗi "trang" là một ảnh chiếm trọn màn hình.
 * ViewPager2 bên trong là một RecyclerView nằm ngang nên dùng lại đúng RecyclerView.Adapter.
 */
public class AnhPagerAdapter extends RecyclerView.Adapter<AnhPagerAdapter.PageViewHolder> {

    static class PageViewHolder extends RecyclerView.ViewHolder {
        final ImageView img;

        PageViewHolder(@NonNull View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.imgLon);
        }
    }

    private final int[] anh;
    /** Trang được mở từ lưới — dùng để gắn tên transition cho NC3. */
    private final int trangMoDau;

    public AnhPagerAdapter(int[] anh, int trangMoDau) {
        this.anh = anh;
        this.trangMoDau = trangMoDau;
    }

    @NonNull
    @Override
    public PageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.page_anh, parent, false);
        return new PageViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull PageViewHolder holder, int position) {
        holder.img.setImageResource(anh[position]);
        // NC3: chỉ trang được mở từ lưới mang tên transition trùng với ô ảnh bên MainActivity.
        // Holder được tái sử dụng nên các trang khác phải xóa tên đi (null).
        holder.img.setTransitionName(position == trangMoDau
                ? AnhAdapter.TEN_CHUYEN_CANH + position
                : null);
    }

    @Override
    public int getItemCount() {
        return anh.length;
    }
}
