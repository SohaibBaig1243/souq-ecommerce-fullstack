package com.marwaeltayeb.souq.view;

import static com.marwaeltayeb.souq.utils.Constant.KEYWORD;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;

import com.marwaeltayeb.souq.R;
import com.marwaeltayeb.souq.adapter.WordAdapter;
import com.marwaeltayeb.souq.databinding.ActivitySearchBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SearchActivity extends AppCompatActivity implements AdapterView.OnItemClickListener, AdapterView.OnItemLongClickListener {

    private static final String HISTORY_DATA = "history_data";
    private static final int DRAWABLE_LEFT = 0;
    private static final int DRAWABLE_RIGHT = 2;

    private ActivitySearchBinding binding;
    private String word;
    private WordAdapter adapter;
    private List<String> list;
    private SharedPreferences sharedpreferences;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setElevation(0);
        }
        binding = DataBindingUtil.setContentView(this, R.layout.activity_search);

        // *** FIX: Initialize SharedPreferences here before using it ***
        sharedpreferences = getSharedPreferences(HISTORY_DATA, Context.MODE_PRIVATE);

        binding.wordList.setOnItemClickListener(this);
        binding.wordList.setOnItemLongClickListener(this);

        // Return a collection view of the values contained in this map
        list = new ArrayList<>(getWords().keySet());
        adapter = new WordAdapter(this, list);
        binding.wordList.setDivider(null);
        binding.wordList.setAdapter(adapter);

        // *** FIX: Set OnClickListener for the Clear All button ***
        binding.clearAll.setOnClickListener(v -> clearAllHistory());

        binding.editQuery.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Do nothing
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Do nothing
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (binding.editQuery.getText().toString().trim().length() >= 1) {
                    binding.editQuery.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_arrow_back, 0, R.drawable.ic_close, 0);
                } else {
                    binding.editQuery.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_arrow_back, 0, R.drawable.ic_search, 0);
                }
            }
        });

        showKeyboard();

        binding.editQuery.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                word = binding.editQuery.getText().toString().trim();
                if (!word.isEmpty()) {
                    setWord(word, word);
                    Intent searchIntent = new Intent(SearchActivity.this, ResultActivity.class);
                    searchIntent.putExtra(KEYWORD, word);
                    startActivity(searchIntent);
                }
                return true;
            }
            return false;
        });

        binding.editQuery.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                if (binding.editQuery.getCompoundDrawables()[DRAWABLE_RIGHT] != null && event.getRawX() >= (binding.editQuery.getRight() - binding.editQuery.getCompoundDrawables()[DRAWABLE_RIGHT].getBounds().width())) {
                    binding.editQuery.getText().clear();
                    return true;
                } else if (binding.editQuery.getCompoundDrawables()[DRAWABLE_LEFT] != null && (event.getRawX() + binding.editQuery.getPaddingLeft()) <= (binding.editQuery.getCompoundDrawables()[DRAWABLE_LEFT].getBounds().width() + binding.editQuery.getLeft())) {
                    onBackPressed();
                    return true;
                }
            }
            return false;
        });
    }

    private void showKeyboard() {
        binding.editQuery.requestFocus();
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.showSoftInput(binding.editQuery, InputMethodManager.SHOW_IMPLICIT);
    }

    public void setWord(String key, String word) {
        SharedPreferences.Editor editor = sharedpreferences.edit();
        editor.putString(key, word);
        editor.apply();
    }

    public Map<String, ?> getWords() {
        return sharedpreferences.getAll();
    }

    public void clearSharedPreferences() {
        sharedpreferences.edit().clear().apply();
    }

    public void clearOneItemInSharedPreferences(String key) {
        sharedpreferences.edit().remove(key).apply();
    }

    // *** FIX: This is the new method for clearing the history ***
    public void clearAllHistory() {
        clearSharedPreferences();
        adapter.clear(); // This clears the data inside the adapter
        adapter.notifyDataSetChanged(); // This tells the ListView to refresh
        Toast.makeText(SearchActivity.this, "Cleared", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        Intent intent = new Intent(getApplicationContext(), ResultActivity.class);
        intent.putExtra(KEYWORD, list.get(position));
        startActivity(intent);
    }

    @Override
    public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
        Log.v("long clicked", "position: " + position);
        word = list.get(position);
        clearOneItemInSharedPreferences(word);
        adapter.remove(word);
        adapter.notifyDataSetChanged();
        Toast.makeText(this, "Removed", Toast.LENGTH_SHORT).show();
        return true;
    }
}
