package com.example.myfile.view.fragments;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.util.Log;
import android.view.*;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;


import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import com.example.myfile.R;
import com.example.myfile.model.MyFile;
import com.example.myfile.adapter.FileAdapter;
import com.example.myfile.utils.UnzipUtils;
import com.example.myfile.utils.ZipUtils;
import com.example.myfile.viewmodel.FileViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;


import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;


public class StorageFragment extends Fragment {


    private static final int REQUEST_PERMISSION = 1;


    private FileViewModel fileViewModel;
    private FileAdapter fileAdapter;
    private RecyclerView recyclerView;


    private TextView txtPath;
    private boolean isGridView = true;


    private File selectedFile;
    private boolean isMoveMode = false;
    private boolean isCopyMode = false;
    private ActionMode actionMode;
    private ActionMode.Callback actionModeCallBack;


    private FloatingActionButton pasteButton;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {


        View view = inflater.inflate(R.layout.fragment_storage, container, false);


        // 1. Toolbar
        Toolbar toolbar = view.findViewById(R.id.toolbarStorage);
        ((AppCompatActivity) requireActivity()).setSupportActionBar(toolbar);
        setHasOptionsMenu(true);


        ActionBar actionBar = ((AppCompatActivity) requireActivity()).getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }


        toolbar.setNavigationOnClickListener(v -> {
            if (fileViewModel.canGoBack()) {
                fileViewModel.goToParentFolder();
            }
        });


        // 2. View binding
        txtPath = view.findViewById(R.id.txtPath);
        pasteButton = view.findViewById(R.id.paste_button);
        recyclerView = view.findViewById(R.id.recyclerView);


        // 3. RecyclerView
        fileAdapter = new FileAdapter();
        setupRecyclerView();


        // 4. ViewModel
        fileViewModel = new ViewModelProvider(requireActivity()).get(FileViewModel.class);
        fileViewModel.getFileList().observe(getViewLifecycleOwner(), files -> {
            fileAdapter.setData(files);
            txtPath.setText(fileViewModel.getCurrentPath());
        });




        // 5. Adapter Events
        fileAdapter.setOnItemClickListener(new FileAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(MyFile file) {
                if (file.isDirectory()) {
                    fileViewModel.loadFiles(file.getPath());
                } else {
                    openFile(new File(file.getPath()));
                }
            }


            @Override
            public void onDelete(MyFile file) {
                showDeleteConfirmation(file);
            }


            @Override
            public void onRename(MyFile file) {
                showRenameDialog(file);
            }


            @Override
            public void onDetail(MyFile file) {
                showFileDetailsDialog(getContext(), file);
            }


            @Override
            public void onSelectionChanged(List<MyFile> selectedFiles) {
                boolean multiSelection = selectedFiles.size()>1;
                if(!selectedFiles.isEmpty()){
                    if(actionMode == null){
                        actionMode = requireActivity().startActionMode(actionModeCallBack);
                    }
                    actionMode.setTitle(selectedFiles.size()+" selected");
                }else{
                    if(actionMode!=null){
                        actionMode.finish();
                    }
                }
            }


            @Override
            public void onFileClicked(MyFile file) {


            }




        });


        // 6. Paste Button
        pasteButton.setOnClickListener(v -> {
            if (selectedFile != null) {
                File destination = new File(fileViewModel.getCurrentPath(), selectedFile.getName());
                if (isCopyMode) {
                    fileViewModel.copyFile(selectedFile, destination);
                } else if (isMoveMode) {
                    fileViewModel.moveFile(selectedFile, destination);
                }


                selectedFile = null;
                isCopyMode = false;
                isMoveMode = false;
                pasteButton.setVisibility(View.GONE);
                fileViewModel.loadFiles(fileViewModel.getCurrentPath());
            }
        });


        // 7. SearchView
        SearchView searchView = view.findViewById(R.id.searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                fileViewModel.searchFiles(query);
                return true;
            }


            @Override
            public boolean onQueryTextChange(String newText) {
                fileViewModel.searchFiles(newText);
                return true;
            }
        });


        // 8. FAB - create folder
        FloatingActionButton fab = view.findViewById(R.id.fab_add_folder);
        fab.setOnClickListener(v -> showCreateFolderDialog());


        // 9. Permission
        checkPermissionAndLoadFiles();


        actionModeCallBack = new ActionMode.Callback() {
            @Override
            public boolean onCreateActionMode(ActionMode mode, Menu menu) {
                mode.getMenuInflater().inflate(R.menu.menu_file_item, menu);
                return true;
            }


            @Override
            public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
                return false;
            }


            @Override
            public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
                List<MyFile> selectedFiles = fileAdapter.getSelectedFiles();
                int id = item.getItemId();


                if (id == R.id.action_rename) {
                    if (selectedFiles.size() == 1) {
                        showRenameDialog(selectedFiles.get(0));
                    }
                    mode.finish();
                    return true;
                } else if (id == R.id.action_delete) {
                    for (MyFile file : selectedFiles) {
                        deleteFileOrFolder(new File(file.getPath()));
                    }
                    Toast.makeText(getContext(), "Deleted", Toast.LENGTH_SHORT).show();
                    fileViewModel.loadFiles(fileViewModel.getCurrentPath());
                    mode.finish();
                    return true;
                } else if (id == R.id.action_copy) {
                    selectedFile = new File(selectedFiles.get(0).getPath()); // chỉ xử lý 1 file
                    isCopyMode = true;
                    isMoveMode = false;
                    pasteButton.setVisibility(View.VISIBLE);
                    mode.finish();
                    return true;
                } else if (id == R.id.action_move){
                    selectedFile = new File(selectedFiles.get(0).getPath());
                    isMoveMode = true;
                    isCopyMode = false;
                    pasteButton.setVisibility(View.VISIBLE);
                    mode.finish();
                    return true;
                } else if (id == R.id.action_zip) {
                    if (!selectedFiles.isEmpty()) {
                        File zipFile = new File(fileViewModel.getCurrentPath(), "archive.zip");
                        List<File> filesToZip = new java.util.ArrayList<>();
                        for (MyFile f : selectedFiles) {
                            filesToZip.add(new File(f.getPath()));
                        }

                        try {
                            ZipUtils.zipFiles(filesToZip, zipFile);
                            Toast.makeText(getContext(), "Zip created", Toast.LENGTH_SHORT).show();
                            fileViewModel.loadFiles(fileViewModel.getCurrentPath());
                        } catch (IOException e) {
                            Toast.makeText(getContext(), "Zip failed", Toast.LENGTH_SHORT).show();
                            e.printStackTrace();
                        }
                    }
                    mode.finish();
                    return true;
                }
                else if (id == R.id.action_unzip) {
                    if (selectedFiles.size() == 1) {
                        File zipFile = new File(selectedFiles.get(0).getPath());
                        File outputDir = new File(fileViewModel.getCurrentPath(), "unzipped");
                        if (!outputDir.exists()) outputDir.mkdir();

                        try {
                            UnzipUtils.unzip(zipFile, outputDir);
                            Toast.makeText(getContext(), "Unzipped successfully", Toast.LENGTH_SHORT).show();
                            fileViewModel.loadFiles(fileViewModel.getCurrentPath());
                        } catch (IOException e) {
                            Toast.makeText(getContext(), "Unzip failed", Toast.LENGTH_SHORT).show();
                            e.printStackTrace();
                        }
                    } else {
                        Toast.makeText(getContext(), "Select exactly one .zip file", Toast.LENGTH_SHORT).show();
                    }
                    mode.finish();
                    return true;
                }



                return false;
            }


            @Override
            public void onDestroyActionMode(ActionMode mode) {
                fileAdapter.clearSelection();
                actionMode = null;
            }
        };


        return view;
    }


    private void setupRecyclerView() {
        if (isGridView) {
            recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));
            fileAdapter.setViewType(FileAdapter.VIEW_TYPE_GRID);
        } else {
            recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
            fileAdapter.setViewType(FileAdapter.VIEW_TYPE_LIST);
        }
        recyclerView.setAdapter(fileAdapter);
    }


    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.menu_storage, menu);
    }


    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_toggle_view) {
            isGridView = !isGridView;
            setupRecyclerView();
            item.setIcon(isGridView ? R.drawable.ic_list_lists : R.drawable.ic_list_grid);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }


    private void checkPermissionAndLoadFiles() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (Environment.isExternalStorageManager()) {
                fileViewModel.loadFiles(Environment.getExternalStorageDirectory().getPath());
            } else {
                Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                Uri uri = Uri.fromParts("package", requireContext().getPackageName(), null);
                intent.setData(uri);
                startActivity(intent);
            }
        } else {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE}, REQUEST_PERMISSION);
            } else {
                fileViewModel.loadFiles(Environment.getExternalStorageDirectory().getPath());
            }
        }
    }


    private void openFile(File file) {
        if (!file.exists()) {
            Toast.makeText(getContext(), "File does not exist", Toast.LENGTH_SHORT).show();
            return;
        }


        Uri fileUri = FileProvider.getUriForFile(
                requireContext(),
                requireContext().getPackageName() + ".provider",
                file
        );


        String mimeType = requireContext().getContentResolver().getType(fileUri);
        if (mimeType == null) mimeType = "*/*";


        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(fileUri, mimeType);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);


        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(getContext(), "No application found to open file", Toast.LENGTH_SHORT).show();
        }
    }


    private void showDeleteConfirmation(MyFile file) {
        new AlertDialog.Builder(getContext())
                .setTitle("Confirm")
                .setMessage("Delete " + file.getName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    File realFile = new File(file.getPath());
                    if (deleteFileOrFolder(realFile)) {
                        Toast.makeText(getContext(), "Deleted", Toast.LENGTH_SHORT).show();
                        fileViewModel.loadFiles(fileViewModel.getCurrentPath());
                    } else {
                        Toast.makeText(getContext(), "Delete failure", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }


    private void showRenameDialog(MyFile file) {
        EditText input = new EditText(getContext());
        input.setText(file.getName());


        new AlertDialog.Builder(getContext())
                .setTitle("Rename")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newName = input.getText().toString().trim();
                    if (newName.isEmpty()) {
                        Toast.makeText(getContext(), "Name cannot be blank", Toast.LENGTH_SHORT).show();
                        return;
                    }


                    File oldFile = new File(file.getPath());
                    File newFile = new File(oldFile.getParent(), newName);


                    if (newFile.exists()) {
                        Toast.makeText(getContext(), "File name already exists", Toast.LENGTH_SHORT).show();
                        return;
                    }


                    if (oldFile.renameTo(newFile)) {
                        Toast.makeText(getContext(), "Renamed successfully", Toast.LENGTH_SHORT).show();
                        fileViewModel.loadFiles(fileViewModel.getCurrentPath());
                    } else {
                        Toast.makeText(getContext(), "Rename failed", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }


    private void showFileDetailsDialog(Context context, MyFile file) {
        File realFile = new File(file.getPath());


        String name = realFile.getName();
        String path = realFile.getAbsolutePath();
        String type = realFile.isDirectory() ? "Folder" : "File";
        long size = realFile.isDirectory() ? getFolderSize(realFile) : realFile.length();
        String lastModified = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
                .format(new Date(realFile.lastModified()));


        String message = "Name: " + name +
                "\nPath: " + path +
                "\nType: " + type +
                "\nSize: " + android.text.format.Formatter.formatFileSize(context, size) +
                "\nLast Modified: " + lastModified;


        new AlertDialog.Builder(context)
                .setTitle("File Details")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }


    private long getFolderSize(File folder) {
        long totalSize = 0;
        File[] files = folder.listFiles();
        if (files != null) {
            for (File f : files) {
                totalSize += f.isFile() ? f.length() : getFolderSize(f);
            }
        }
        return totalSize;
    }


    private boolean deleteFileOrFolder(File file) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteFileOrFolder(child);
                }
            }
        }
        return file.delete();
    }


    private void showCreateFolderDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Create new folder");


        final EditText input = new EditText(getContext());
        input.setHint("Enter folder name");
        builder.setView(input);


        builder.setPositiveButton("Create", (dialog, which) -> {
            String folderName = input.getText().toString().trim();
            if (!folderName.isEmpty()) {
                createFolder(folderName);
            } else {
                Toast.makeText(getContext(), "Folder name cannot be empty", Toast.LENGTH_SHORT).show();
            }
        });


        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());


        builder.show();
    }


    private void createFolder(String folderName) {
        String currentPath = fileViewModel.getCurrentPath();
        File newFolder = new File(currentPath, folderName);


        if (!newFolder.exists()) {
            boolean success = newFolder.mkdir();
            if (success) {
                Toast.makeText(getContext(), "Folder created successfully", Toast.LENGTH_SHORT).show();
                fileViewModel.loadFiles(currentPath);
            } else {
                Toast.makeText(getContext(), "Unable to create folder", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(getContext(), "Directory already exists", Toast.LENGTH_SHORT).show();
        }
    }


    private void showFileOptionsDialog(File file) {
        new AlertDialog.Builder(getContext())
                .setTitle("Select option")
                .setItems(new CharSequence[]{"Copy", "Move"}, (dialog, which) -> {
                    selectedFile = file;
                    isCopyMode = (which == 0);
                    isMoveMode = (which == 1);
                    pasteButton.setVisibility(View.VISIBLE);
                    Toast.makeText(getContext(), "Select destination and press Paste", Toast.LENGTH_SHORT).show();
                })
                .show();
    }


    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        if (requestCode == REQUEST_PERMISSION) {
            boolean granted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    granted = false;
                    break;
                }
            }


            if (granted) {
                fileViewModel.loadFiles(Environment.getExternalStorageDirectory().getPath());
            } else {
                Toast.makeText(getContext(), "Permission needed to access storage", Toast.LENGTH_LONG).show();
            }
        }
    }






}
