package com.example.todolist

import android.os.Bundle
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer

class MainActivity : ComponentActivity() {

    // "ObservableCollection" equivalent: LiveData list (auto-updates UI when we change it)
    private val todoListLive = MutableLiveData<MutableList<ToDo>>(mutableListOf())

    private var selectedIndex: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val titleEntry = findViewById<EditText>(R.id.titleEntry)
        val detailsEntry = findViewById<EditText>(R.id.detailsEntry)

        val addBtn = findViewById<Button>(R.id.addBtn)
        val editBtn = findViewById<Button>(R.id.editBtn)
        val deleteBtn = findViewById<Button>(R.id.deleteBtn)

        val todoLV = findViewById<ListView>(R.id.todoLV)

        // Adapter for ListView
        val adapter = object : ArrayAdapter<ToDo>(
            this,
            android.R.layout.simple_list_item_1,
            mutableListOf()
        ) {
            override fun getView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup): android.view.View {
                val view = super.getView(position, convertView, parent)
                val item = getItem(position)
                val textView = view.findViewById<TextView>(android.R.id.text1)

                textView.text = "${position + 1}. ${item?.title}\n${item?.detail}"

                return view
            }
        }
        todoLV.adapter = adapter

        // Observe changes (like ObservableCollection)
        todoListLive.observe(this, Observer { list ->
            adapter.clear()
            adapter.addAll(list)
            adapter.notifyDataSetChanged()
        })

        // Select item to edit/delete
        todoLV.setOnItemClickListener { _, _, position, _ ->
            val list = todoListLive.value ?: mutableListOf()
            val item = list[position]

            selectedIndex = position
            titleEntry.setText(item.title)
            detailsEntry.setText(item.detail)

            editBtn.isEnabled = true
            deleteBtn.isEnabled = true
        }

        addBtn.setOnClickListener {
            val title = titleEntry.text.toString().trim()
            val detail = detailsEntry.text.toString().trim()

            if (title.isBlank()) {
                Toast.makeText(this, "Title is required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val list = todoListLive.value ?: mutableListOf()
            list.add(ToDo(title, detail))
            todoListLive.value = list

            clearInputs(titleEntry, detailsEntry)
            resetSelection(editBtn, deleteBtn)
        }

        editBtn.setOnClickListener {
            val title = titleEntry.text.toString().trim()
            val detail = detailsEntry.text.toString().trim()

            if (selectedIndex == -1) return@setOnClickListener
            if (title.isBlank()) {
                Toast.makeText(this, "Title is required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val list = todoListLive.value ?: mutableListOf()
            list[selectedIndex].title = title
            list[selectedIndex].detail = detail
            todoListLive.value = list

            clearInputs(titleEntry, detailsEntry)
            resetSelection(editBtn, deleteBtn)
        }

        deleteBtn.setOnClickListener {
            if (selectedIndex == -1) return@setOnClickListener

            val list = todoListLive.value ?: mutableListOf()
            list.removeAt(selectedIndex)
            todoListLive.value = list

            clearInputs(titleEntry, detailsEntry)
            resetSelection(editBtn, deleteBtn)
        }
    }

    private fun clearInputs(title: EditText, detail: EditText) {
        title.setText("")
        detail.setText("")
        title.requestFocus()
    }

    private fun resetSelection(editBtn: Button, deleteBtn: Button) {
        selectedIndex = -1
        editBtn.isEnabled = false
        deleteBtn.isEnabled = false
    }
}