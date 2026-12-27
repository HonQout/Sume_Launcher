package com.qch.sumelauncher.ui.settings.permission;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.qch.sumelauncher.R;
import com.qch.sumelauncher.data.model.permission.PermissionModel;
import com.qch.sumelauncher.databinding.FragmentPermissionBinding;
import com.qch.sumelauncher.ui.general.InkDialog;
import com.qch.sumelauncher.ui.recyclerview.adapter.OnItemClickListener;
import com.qch.sumelauncher.ui.recyclerview.adapter.PermissionListAdapter;

import java.util.ArrayList;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class PermissionFragment extends Fragment {
    private static final String TAG = "PermissionFragment";
    private FragmentPermissionBinding binding;
    private PermissionViewModel viewModel;

    public PermissionFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(PermissionViewModel.class);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentPermissionBinding.inflate(inflater, container, false);
        binding.fPermissionRv.setLayoutManager(new LinearLayoutManager(requireContext()));
        PermissionListAdapter adapter = new PermissionListAdapter(new ArrayList<>());
        adapter.setOnItemClickListener(new OnItemClickListener<>() {
            @Override
            public void onItemClick(PermissionModel item, View view) {
                new InkDialog.Builder(requireContext())
                        .setTitle(item.getLabel())
                        .setMessage(item.getDescription())
                        .setPositiveButton(R.string.confirm, (dialog, which) -> dialog.dismiss())
                        .create()
                        .show();
            }

            @Override
            public boolean onItemLongClick(PermissionModel item, View view) {
                return false;
            }
        });
        binding.fPermissionRv.setAdapter(adapter);
        viewModel.getRequestedPermissionModelList().observe(getViewLifecycleOwner(), adapter::setList);
        return binding.getRoot();
    }
}