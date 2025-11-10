package com.proyectocontextualizacion.app

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.example.proyectocontextualizacion.app.R
import com.proyectocontextualizacion.app.Utils

private val Unit.tvItemPrice: Int
    get() {
        TODO()
    }
private val Unit.tvItemName: Int
    get() {
        TODO()
    }
private val Unit.ivItemImage: Int
    get() {
        TODO()
    }

class ProductAdapter(private val ctx: Context, private val items: List<Product>) : BaseAdapter() {
    override fun getCount(): Int = items.size
    override fun getItem(position: Int): Any = items[position]
    override fun getItemId(position: Int): Long = items[position].id.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(ctx).inflate(R.layout.item_product_grid, parent, false)
        val iv = view.findViewById<ImageView>(R.id.ivItemImage)
        val tvName = view.findViewById<TextView>(R.id.tvItemName)
        val tvPrice = view.findViewById<TextView>(R.id.tvItemPrice)

        val p = items[position]
        tvName.text = p.name
        tvPrice.text = Utils.formatCurrency(p.price)


        if (!p.imageResName.isNullOrEmpty()) {
            val resId = ctx.resources.getIdentifier(p.imageResName, "drawable", ctx.packageName)
            if (resId != 0) iv.setImageDrawable(ContextCompat.getDrawable(ctx, resId))
            else iv.setImageResource(R.drawable.ic_launcher_foreground)
        } else {
            iv.setImageResource(R.drawable.ic_launcher_foreground)
        }

        return view
    }
}