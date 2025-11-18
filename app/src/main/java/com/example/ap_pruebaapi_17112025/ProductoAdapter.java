package com.example.ap_pruebaapi_17112025;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Locale;

public class ProductoAdapter extends ArrayAdapter<Producto> {
    public ProductoAdapter(@NonNull Context context, ArrayList<Producto> productos) {
        super(context, 0, productos);
    }

    @Override
public View getView(int position, View convertView, ViewGroup parent){
        if(convertView == null){
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_producto,parent,false);
        }
        Producto p = getItem(position);
        TextView tvProducto = convertView.findViewById(R.id.tvItemProducto);
        TextView tvPrecio = convertView.findViewById(R.id.tvItemPrecio);
        TextView tvCategoria = convertView.findViewById(R.id.tvItemCategoria);

        if (p != null) {
            tvProducto.setText(p.getProducto1());
            tvPrecio.setText(String.format("Precio: %.2f Bs", p.getPrecio()));
            tvCategoria.setText(p.getCategoria());
        }
        return convertView;
    }
}




