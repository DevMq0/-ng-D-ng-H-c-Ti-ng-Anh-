package com.example.apphoctienganh.hoctuvung;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.apphoctienganh.R;

import java.util.ArrayList;

public class DSTuVungAdapter extends BaseAdapter {
    private final Context context;
    private ArrayList<TuVung> tuVungList;
    private final LayoutInflater inflater;

    public DSTuVungAdapter(Context context, ArrayList<TuVung> tuVungList) {
        this.context = context;
        this.tuVungList = tuVungList;
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return tuVungList != null ? tuVungList.size() : 0;
    }

    @Override
    public Object getItem(int position) {
        return tuVungList != null ? tuVungList.get(position) : null;
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_tuvung, parent, false);
            holder = new ViewHolder();
            holder.tvDapAn = convertView.findViewById(R.id.tvDapAn);
            holder.tvDichNghia = convertView.findViewById(R.id.tvDichNghia);
            holder.tvLoaiTu = convertView.findViewById(R.id.tvLoaiTu);
            holder.imgAnh = convertView.findViewById(R.id.imgAnh);
            holder.imgVolume = convertView.findViewById(R.id.imgVolume);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        TuVung tuVung = tuVungList.get(position);

        // Hiển thị từ tiếng Anh
        if (holder.tvDapAn != null) {
            holder.tvDapAn.setText(tuVung.getDapan());
        }

        // Hiển thị nghĩa tiếng Việt
        if (holder.tvDichNghia != null) {
            holder.tvDichNghia.setText(tuVung.getDichnghia());
        }

        // Hiển thị loại từ
        if (holder.tvLoaiTu != null) {
            String loaiTu = tuVung.getLoaitu();
            if (loaiTu != null && !loaiTu.trim().isEmpty()) {
                holder.tvLoaiTu.setText(context.getString(R.string.word_type_format, loaiTu));
                holder.tvLoaiTu.setVisibility(View.VISIBLE);
            } else {
                holder.tvLoaiTu.setVisibility(View.GONE);
            }
        }

        // Hiển thị hình ảnh nếu có
        if (holder.imgAnh != null) {
            byte[] anhBytes = tuVung.getAnh();
            if (anhBytes != null && anhBytes.length > 0) {
                try {
                    Bitmap bitmap = BitmapFactory.decodeByteArray(anhBytes, 0, anhBytes.length);
                    holder.imgAnh.setImageBitmap(bitmap);
                    holder.imgAnh.setVisibility(View.VISIBLE);
                } catch (Exception e) {
                    // Hiển thị icon từ vựng mặc định khi có lỗi
                    holder.imgAnh.setImageResource(R.drawable.tuvung);
                    holder.imgAnh.setVisibility(View.VISIBLE);
                }
            } else {
                // Hiển thị icon từ vựng mặc định
                holder.imgAnh.setImageResource(R.drawable.tuvung);
                holder.imgAnh.setVisibility(View.VISIBLE);
            }
        }

        // Thiết lập nút phát âm
        if (holder.imgVolume != null) {
            holder.imgVolume.setOnClickListener(v -> {
                // TODO: Implement text-to-speech functionality
                // Tạm thời hiển thị toast
                android.widget.Toast.makeText(context, "Phát âm: " + tuVung.getDapan(), android.widget.Toast.LENGTH_SHORT).show();
            });
        }

        return convertView;
    }

    static class ViewHolder {
        TextView tvDapAn;
        TextView tvDichNghia;
        TextView tvLoaiTu;
        ImageView imgAnh;
        ImageView imgVolume;
    }

    public void updateData(ArrayList<TuVung> newData) {
        this.tuVungList = newData;
        notifyDataSetChanged();
    }
}
