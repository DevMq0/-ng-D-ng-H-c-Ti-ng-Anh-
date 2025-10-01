package com.example.apphoctienganh.bohoctap;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.apphoctienganh.R;

import java.util.List;

public class BoHocTapAdapter extends BaseAdapter {
    private static final String TAG = "BoHocTapAdapter";
    private Context context;
    private int layout;
    private List<BoHocTap> boHocTapList;

    public BoHocTapAdapter(Context context, int layout, List<BoHocTap> boHocTapList) {
        this.context = context;
        this.layout = layout;
        this.boHocTapList = boHocTapList;
        Log.d(TAG, "Adapter created with " + (boHocTapList != null ? boHocTapList.size() : 0) + " items");
    }

    @Override
    public int getCount() {
        return boHocTapList != null ? boHocTapList.size() : 0;
    }

    @Override
    public Object getItem(int position) {
        if (boHocTapList != null && position >= 0 && position < boHocTapList.size()) {
            return boHocTapList.get(position);
        }
        return null;
    }

    @Override
    public long getItemId(int position) {
        if (boHocTapList != null && position >= 0 && position < boHocTapList.size()) {
            return boHocTapList.get(position).getIdBo();
        }
        return position;
    }

    private static class ViewHolder {
        TextView txtTenBo;
        TextView txtMoTa;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        try {
            if (convertView == null) {
                holder = new ViewHolder();
                LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                convertView = inflater.inflate(layout, null);

                // Thông minh xử lý các ID khác nhau dựa trên layout
                holder.txtTenBo = findTextViewById(convertView);
                holder.txtMoTa = findDescriptionTextView(convertView);

                convertView.setTag(holder);
                Log.d(TAG, "Created new view holder for position " + position);
            } else {
                holder = (ViewHolder) convertView.getTag();
            }

            // Kiểm tra dữ li��u hợp lệ
            if (boHocTapList != null && position >= 0 && position < boHocTapList.size()) {
                BoHocTap boHT = boHocTapList.get(position);

                if (holder.txtTenBo != null && boHT != null) {
                    String tenBo = boHT.getTenBo();
                    if (tenBo != null && !tenBo.trim().isEmpty()) {
                        holder.txtTenBo.setText(tenBo);
                    } else {
                        holder.txtTenBo.setText("Bài học " + (position + 1));
                    }

                    // Nếu có TextView mô tả, hiển thị thông tin thêm
                    if (holder.txtMoTa != null) {
                        holder.txtMoTa.setText("ID: " + boHT.getIdBo() + " - Sẵn sàng học");
                    }

                    Log.d(TAG, "Set data for position " + position + ": " + tenBo);
                } else {
                    Log.w(TAG, "Null holder or data at position " + position);
                    if (holder.txtTenBo != null) {
                        holder.txtTenBo.setText("Lỗi dữ liệu");
                    }
                }
            } else {
                Log.w(TAG, "Invalid position or null data: " + position);
                if (holder.txtTenBo != null) {
                    holder.txtTenBo.setText("Không có dữ liệu");
                }
            }

        } catch (Exception e) {
            Log.e(TAG, "Error in getView at position " + position + ": " + e.getMessage(), e);
            // Tạo view fallback khi có lỗi
            if (convertView == null) {
                LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                convertView = inflater.inflate(android.R.layout.simple_list_item_1, null);
            }
            TextView fallbackText = convertView.findViewById(android.R.id.text1);
            if (fallbackText != null) {
                fallbackText.setText("Lỗi hiển thị - Vị trí " + position);
            }
        }

        return convertView;
    }

    private TextView findTextViewById(View convertView) {
        // Thử tìm các ID có thể có theo thứ tự ưu tiên
        TextView txtTenBo = convertView.findViewById(R.id.txtTenBoTuVung);
        if (txtTenBo == null) {
            txtTenBo = convertView.findViewById(R.id.txtTenBo);
        }
        if (txtTenBo == null) {
            txtTenBo = convertView.findViewById(R.id.tvTenBo);
        }

        if (txtTenBo == null) {
            Log.w(TAG, "Could not find main text view in layout");
        }

        return txtTenBo;
    }

    private TextView findDescriptionTextView(View convertView) {
        // Tìm TextView phụ để hiển thị mô tả
        TextView txtMoTa = convertView.findViewById(R.id.txtMoTa);
        if (txtMoTa == null) {
            txtMoTa = convertView.findViewById(R.id.txtSoLuongTu);
        }
        if (txtMoTa == null) {
            txtMoTa = convertView.findViewById(R.id.txtSoLuongCau);
        }

        return txtMoTa; // Có thể null, không sao
    }

    // Phương thức để cập nhật dữ liệu
    public void updateData(List<BoHocTap> newData) {
        this.boHocTapList = newData;
        notifyDataSetChanged();
        Log.d(TAG, "Data updated with " + (newData != null ? newData.size() : 0) + " items");
    }
}
