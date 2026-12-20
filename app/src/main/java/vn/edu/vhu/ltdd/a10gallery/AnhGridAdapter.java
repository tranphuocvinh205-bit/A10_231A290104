package vn.edu.vhu.ltdd.a10gallery;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

/**
 * NC1: Adapter kiểu Lab A9 — BaseAdapter + ViewHolder tự viết bằng setTag/getTag.
 * Không có LayoutManager: cách sắp xếp do chính GridView quyết định.
 */
public class AnhGridAdapter extends BaseAdapter {

    static class ViewHolder {
        ImageView img;
        TextView tv;
    }

    private final LayoutInflater inflater;
    private final int[] anh;
    private final String[] chuThich;

    public AnhGridAdapter(Context context, int[] anh, String[] chuThich) {
        this.inflater = LayoutInflater.from(context);
        this.anh = anh;
        this.chuThich = chuThich;
    }

    @Override
    public int getCount() {
        return anh.length;
    }

    @Override
    public Object getItem(int position) {
        return chuThich[position];
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder vh;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_anh_grid, parent, false);
            vh = new ViewHolder();
            vh.img = convertView.findViewById(R.id.imgAnhGrid);
            vh.tv = convertView.findViewById(R.id.tvChuThichGrid);
            convertView.setTag(vh);              // tự giữ tham chiếu View
        } else {
            vh = (ViewHolder) convertView.getTag();
        }
        vh.img.setImageResource(anh[position]);
        vh.tv.setText(chuThich[position]);
        return convertView;
    }
}
