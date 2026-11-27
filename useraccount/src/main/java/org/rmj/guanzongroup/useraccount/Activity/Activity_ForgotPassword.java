package org.rmj.guanzongroup.useraccount.Activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.Toast;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textview.MaterialTextView;

import org.rmj.g3appdriver.etc.MessageBox;
import org.rmj.g3appdriver.utils.Dialogs.Dialog_Loading;
import org.rmj.guanzongroup.useraccount.Etc.LogType;
import org.rmj.guanzongroup.useraccount.Model.ForgotPasswordInfoModel;
import org.rmj.guanzongroup.useraccount.R;
import org.rmj.guanzongroup.useraccount.ViewModel.VMAccountAuthentication;

import java.util.Objects;

public class Activity_ForgotPassword extends AppCompatActivity {

    private VMAccountAuthentication mViewModel;
    private MaterialToolbar toolbar;
    private Dialog_Loading poLoading;
    private MessageBox poDialogx;
    private TextInputEditText tie_id, tie_newPassword;
    private MaterialButton btn_change;

    private View view_otp;
    private TextInputEditText tie_otp1, tie_otp2, tie_otp3, tie_otp4, tie_otp5, tie_otp6;
    private MaterialTextView mtv_resend;
    private MaterialButton btn_submit, btn_cancel;

    private String lsOTP = "", lsUserID = "";

    public boolean isClicked = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_forgot_password);

        mViewModel = new ViewModelProvider(Activity_ForgotPassword.this)
                .get(VMAccountAuthentication.class);

        poLoading = new Dialog_Loading(Activity_ForgotPassword.this);
        poDialogx = new MessageBox(Activity_ForgotPassword.this);

        initViews();
        setUpToolbar();
        initListener();

        poDialogx.initDialog();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if(item.getItemId() == android.R.id.home){
            finish();
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }

    private void initViews() {

        poDialogx = new MessageBox(Activity_ForgotPassword.this);

        toolbar = findViewById(R.id.toolbar);

        tie_id = findViewById(R.id.tie_id);
        tie_newPassword = findViewById(R.id.tie_newPassword);
        btn_change = findViewById(R.id.btn_change);

        view_otp = findViewById(R.id.view_otp);
        tie_otp1 = view_otp.findViewById(R.id.tie_otp1);
        tie_otp2 = view_otp.findViewById(R.id.tie_otp2);
        tie_otp3 = view_otp.findViewById(R.id.tie_otp3);
        tie_otp4 = view_otp.findViewById(R.id.tie_otp4);
        tie_otp5 = view_otp.findViewById(R.id.tie_otp5);
        tie_otp6 = view_otp.findViewById(R.id.tie_otp6);

        mtv_resend = view_otp.findViewById(R.id.mtv_resend);

        btn_submit = view_otp.findViewById(R.id.btn_submit);
        btn_cancel = view_otp.findViewById(R.id.btn_cancel);
    }

    private void setUpToolbar() {
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("");
    }

    private boolean isDataValid(){

        if (tie_id.getText() == null || tie_id.getText().toString().isEmpty()){
            tie_id.requestFocus();
            Toast.makeText(this, "Account ID is empty", Toast.LENGTH_SHORT).show();

            return false;
        }else if (tie_newPassword.getText() == null || tie_newPassword.getText().toString().isEmpty()) {
            tie_newPassword.requestFocus();
            Toast.makeText(this, "New password is empty", Toast.LENGTH_SHORT).show();

            return false;
        }else if (!tie_newPassword.getText().toString().matches("^[a-zA-Z0-9]+$")){
            tie_newPassword.requestFocus();
            Toast.makeText(this, "Password format is invalid", Toast.LENGTH_SHORT).show();

            return false;
        }
        return true;
    }

    private void clearOTPs(){
        tie_otp1.setText("");
        tie_otp2.setText("");
        tie_otp3.setText("");
        tie_otp4.setText("");
        tie_otp5.setText("");
        tie_otp6.setText("");

        tie_otp1.requestFocus();
    }

    private void sendVerification(){

        mViewModel.VerifyPassword(tie_id.getText().toString(), new VMAccountAuthentication.VerifyAccountCallback() {
            @Override
            public void onLoad() {
                poLoading.initDialog("Forgot Password", "Verifying account. Please wait . . ");
                poLoading.show();
            }

            @Override
            public void onSuccess(String fsOTP, String fsUserID) {
                poLoading.dismiss();

                lsOTP = fsOTP;
                lsUserID = fsUserID;

                view_otp.setAnimation(AnimationUtils.loadAnimation(Activity_ForgotPassword.this, R.anim.anim_slide_down));
                view_otp.setVisibility(View.VISIBLE);

                clearOTPs();
            }

            @Override
            public void onFailed(String fsMessage) {
                poLoading.dismiss();

                poDialogx.setIcon(R.drawable.baseline_error_24);
                poDialogx.setTitle("Forgot Password");
                poDialogx.setMessage(fsMessage);
                poDialogx.setPositiveButton("Okay", new MessageBox.DialogButton() {
                    @Override
                    public void OnButtonClick(View view, AlertDialog dialog) {
                        dialog.dismiss();
                    }
                });

                poDialogx.show();
            }
        });

    }

    private void initListener(){

        tie_otp1.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {}

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                if (charSequence.length() > 0) tie_otp2.requestFocus();
            }

            @Override
            public void afterTextChanged(Editable editable) {}
        });

        tie_otp2.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {}

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                if (charSequence.length() > 0){
                    tie_otp3.requestFocus();
                }else {
                    tie_otp1.requestFocus();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {}
        });

        tie_otp3.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {}

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                if (charSequence.length() > 0){
                    tie_otp4.requestFocus();
                }else {
                    tie_otp2.requestFocus();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {}
        });

        tie_otp4.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {}

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                if (charSequence.length() > 0){
                    tie_otp5.requestFocus();
                }else {
                    tie_otp3.requestFocus();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {}
        });

        tie_otp5.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {}

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                if (charSequence.length() > 0){
                    tie_otp6.requestFocus();
                }else {
                    tie_otp4.requestFocus();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {}
        });

        tie_otp6.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {}

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                if (charSequence.length() < 1){
                    tie_otp5.requestFocus();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {}
        });

        btn_change.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (!isDataValid()) return;
                sendVerification();
            }
        });

        mtv_resend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                poDialogx.setTitle("Forgot Password");
                poDialogx.setIcon(R.drawable.ic_baseline_confirmation_pin_24);
                poDialogx.setMessage("Resend again another code?");
                poDialogx.setPositiveButton("No", new MessageBox.DialogButton() {
                    @Override
                    public void OnButtonClick(View view, AlertDialog dialog) {
                        dialog.dismiss();
                    }
                });
                poDialogx.setNegativeButton("Yes", new MessageBox.DialogButton() {
                    @Override
                    public void OnButtonClick(View view, AlertDialog dialog) {
                        dialog.dismiss();
                        sendVerification();
                    }
                });

                poDialogx.show();
            }
        });

        btn_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String lsFinalOTP = "";
                if (tie_otp1.getText() == null || tie_otp1.getText().toString().isEmpty()){
                    tie_otp1.requestFocus();
                    return;
                }else if (tie_otp2.getText() == null || tie_otp2.getText().toString().isEmpty()){
                    tie_otp2.requestFocus();
                    return;
                }else if (tie_otp3.getText() == null || tie_otp3.getText().toString().isEmpty()){
                    tie_otp3.requestFocus();
                    return;
                }else if (tie_otp4.getText() == null || tie_otp4.getText().toString().isEmpty()){
                    tie_otp4.requestFocus();
                    return;
                }else if (tie_otp5.getText() == null || tie_otp5.getText().toString().isEmpty()){
                    tie_otp5.requestFocus();
                    return;
                }else if (tie_otp6.getText() == null || tie_otp6.getText().toString().isEmpty()){
                    tie_otp6.requestFocus();
                    return;
                }

                lsFinalOTP = tie_otp1.getText().toString() + tie_otp2.getText().toString() + tie_otp3.getText().toString() +
                        tie_otp4.getText().toString() + tie_otp5.getText().toString() + tie_otp6.getText().toString();

                if (!lsFinalOTP.equalsIgnoreCase(lsOTP)){
                    clearOTPs();
                    return;
                }

                mViewModel.ForgotPassword(tie_newPassword.getText().toString(), lsUserID, new VMAccountAuthentication.ForgotPasswordCallback() {
                    @Override
                    public void onLoad() {
                        poLoading.initDialog("Forgot Password", "Updating password. Please wait . .");
                        poLoading.show();
                    }

                    @Override
                    public void onSuccess() {
                        poLoading.dismiss();

                        poDialogx.setIcon(R.drawable.ic_baseline_message_24);
                        poDialogx.setTitle("Forgot Password");
                        poDialogx.setMessage("Password updated successfully");
                        poDialogx.setPositiveButton("Okay", new MessageBox.DialogButton() {
                            @Override
                            public void OnButtonClick(View view, AlertDialog dialog) {
                                dialog.dismiss();
                                finish();
                            }
                        });
                        poDialogx.show();
                    }

                    @Override
                    public void onFailed(String message) {
                        poLoading.dismiss();

                        poDialogx.setIcon(R.drawable.baseline_error_24);
                        poDialogx.setTitle("Forgot Password");
                        poDialogx.setMessage(message);
                        poDialogx.setPositiveButton("Okay", new MessageBox.DialogButton() {
                            @Override
                            public void OnButtonClick(View view, AlertDialog dialog) {
                                dialog.dismiss();

                                view_otp.setAnimation(AnimationUtils.loadAnimation(Activity_ForgotPassword.this, R.anim.anim_slide_down));
                                view_otp.setVisibility(View.GONE);
                            }
                        });
                        poDialogx.show();
                    }
                });
            }
        });

        btn_cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                view_otp.setAnimation(AnimationUtils.loadAnimation(Activity_ForgotPassword.this, R.anim.anim_slide_down));
                view_otp.setVisibility(View.GONE);
            }
        });
    }

    private void retrievePassword() {

        String lsEmailxx = Objects.requireNonNull(tie_id.getText().toString().trim());
        ForgotPasswordInfoModel infoModel = new ForgotPasswordInfoModel(LogType.EMAIL, lsEmailxx);

        if(infoModel.isDataNotEmpty()) {
            try {
                mViewModel.RetrievePassword(infoModel.getLogUser(), new VMAccountAuthentication.AuthTransactionCallback() {
                    @Override
                    public void onLoad() {
                        poLoading = new Dialog_Loading(Activity_ForgotPassword.this);
                        poLoading.initDialog("Resending Password", "Please wait while re-sending your password to your email.");
                        poLoading.show();
                    }

                    @Override
                    public void onSuccess(String fsMessage) {
                        poLoading.dismiss();

                        poDialogx.setIcon(R.drawable.ic_baseline_message_24);
                        poDialogx.setTitle("Forgot Password");
                        poDialogx.setMessage(fsMessage);
                        poDialogx.setPositiveButton("Dismiss", new MessageBox.DialogButton() {
                            @Override
                            public void OnButtonClick(View view, AlertDialog dialog) {
                                isClicked = false;
                                dialog.dismiss();
                                finish();
                            }
                        });

                        poDialogx.show();
                    }

                    @Override
                    public void onFailed(String fsMessage) {
                        poLoading.dismiss();

                        poDialogx.setIcon(R.drawable.baseline_error_24);
                        poDialogx.setTitle("Forgot Password");
                        poDialogx.setMessage(fsMessage);
                        poDialogx.setPositiveButton("Dismiss", new MessageBox.DialogButton() {
                            @Override
                            public void OnButtonClick(View view, AlertDialog dialog) {
                                isClicked = false;
                                dialog.dismiss();
                            }
                        });

                        poDialogx.show();

                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                isClicked = false;
            }
        } else {

            poDialogx.setIcon(R.drawable.baseline_error_24);
            poDialogx.setTitle("Forgot Password");
            poDialogx.setMessage(infoModel.getMessage());
            poDialogx.setPositiveButton("Dismiss", new MessageBox.DialogButton() {
                @Override
                public void OnButtonClick(View view, AlertDialog dialog) {
                    isClicked = false;
                    dialog.dismiss();
                }
            });

            poDialogx.show();

        }
    }

}