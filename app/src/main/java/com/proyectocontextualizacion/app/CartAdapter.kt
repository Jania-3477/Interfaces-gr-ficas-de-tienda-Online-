package com.proyectocontextualizacion.app

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.proyectocontextualizacion.app.models.CartItem
import com.proyectocontextualizacion.app.models.Product

private val Any.ivCartImage: Int
    get() {
        TODO()
    }
private val Any.btnRemove: Int
    get() {
        TODO()
    }
private val Any.btnQtyPlus: Int
    get() {
        TODO()
    }
private val Any.btnQtyMinus: Int
    get() {
        TODO()
    }
private val Any.tvCartPrice: Int
    get() {
        TODO()
    }
private val Any.tvCartQty: Int
    get() {
        TODO()
    }
private val Any.tvCartName: Int
    get() {
        TODO()
    }
private val Any.item_cart: Any
    get() {
        TODO()
    }

class CartAdapter(
    private val context: Context,
    private val items: MutableList<Pair<CartItem, Product?>>,
    private val listener: Listener
) : RecyclerView.Adapter<CartAdapter.VH>() {

    interface Listener {
        fun onRemove(cartItem: CartItem)
        fun onChangeQuantity(cartItem: CartItem, newQty: Int)
    }

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvCartName)
        val tvQty: TextView = view.findViewById(R.id.tvCartQty)
        val tvPrice: TextView = view.findViewById(R.id.tvCartPrice)
        val btnMinus: Button = view.findViewById(R.id.btnQtyMinus)
        val btnPlus: Button = view.findViewById(R.id.btnQtyPlus)
        val btnRemove: Button = view.findViewById(R.id.btnRemove)
        val iv: ImageView? = view.findViewById(R.id.ivCartImage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val (cartItem, product) = items[position]
        holder.tvName.text = product?.name ?: "Producto"
        holder.tvQty.text = "Cantidad: ${cartItem.quantity}"
        holder.tvPrice.text = "¢ ${(product?.price ?: 0.0) * cartItem.quantity}"

        holder.btnMinus.setOnClickListener {
            val newQ = (cartItem.quantity - 1).coerceAtLeast(1)
            listener.onChangeQuantity(cartItem, newQ)
        }

        holder.btnPlus.setOnClickListener {
            val newQ = cartItem.quantity + 1
            listener.onChangeQuantity(cartItem, newQ)
        }

        holder.btnRemove.setOnClickListener { listener.onRemove(cartItem) }


        product?.image?.let { imgName ->
            val resId = context.resources.getIdentifier(imgName, "drawable", context.packageName)
            if (resId != 0) holder.iv?.setImageResource(resId)
        }
    }

    override fun getItemCount(): Int = items.size
}
