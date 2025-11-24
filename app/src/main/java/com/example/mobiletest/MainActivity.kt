package com.example.mobiletest

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mobiletest.bean.Response
import com.example.mobiletest.bean.Segment
import com.example.mobiletest.viewmodel.BookingViewModel

class MainActivity : AppCompatActivity() {

    private val TAG: String = "MainActivity"
    private val viewModel: BookingViewModel by viewModels()

    private var btnLoading: Button? = null
    private var btnNew: Button? = null
    private var rvList: RecyclerView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        initView()
        initListener()
    }

    private fun initView() {
        btnLoading = findViewById(R.id.btn_loading)
        btnNew = findViewById(R.id.btn_new)
        btnLoading?.setOnClickListener { viewModel.fetchData(this) }
        btnNew?.setOnClickListener { viewModel.fetchNewData(this) }
        rvList = findViewById(R.id.rv_list)
        rvList?.layoutManager = LinearLayoutManager(this)
        rvList?.addItemDecoration(DividerItemDecoration(this, DividerItemDecoration.VERTICAL))
    }

    private fun initListener() {
        viewModel.uiState.observe(this) { state ->
            when (state) {
                is Response.Loading -> {
                    Log.i(TAG, "数据加载中...")
                }

                is Response.Success -> {
                    // 更新UI
                    Log.i(TAG, "数据更新: ${state.data}")
                    rvList?.adapter = SimpleAdapter(state.data.segments)
                    rvList?.scrollToPosition(rvList?.adapter?.itemCount?.minus(1) ?: 0)
                }

                is Response.Failed -> {
                    Toast.makeText(this, state.exception.message.orEmpty(), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    class SimpleAdapter(private val items: List<Segment>) :
        RecyclerView.Adapter<SimpleViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SimpleViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_booking, parent, false)
            return SimpleViewHolder(view)
        }

        override fun onBindViewHolder(holder: SimpleViewHolder, position: Int) {
            holder.bindView(items[position])
        }

        override fun getItemCount() = items.size
    }

    class SimpleViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvOrigin: TextView = itemView.findViewById(R.id.tv_origin)
        private val tvDestination: TextView = itemView.findViewById(R.id.tv_destination)
        private val tvNumber: TextView = itemView.findViewById(R.id.tv_number)

        @SuppressLint("SetTextI18n")
        fun bindView(item: Segment) {
            item.originDestPair?.run {
                tvDestination.text = "destination: ${destination?.displayName.orEmpty()}"
                tvOrigin.text = "origin: ${origin?.displayName.orEmpty()}"
                tvNumber.text = "${(adapterPosition + 1)}"
            }
        }
    }

}