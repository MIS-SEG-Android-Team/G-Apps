package org.rmj.guanzongroup.gconnect.Activity;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import org.rmj.g3appdriver.etc.LoadDialog;
import org.rmj.g3appdriver.etc.MessageBox;
import org.rmj.guanzongroup.ganado.Dialog.DialogDisclosure;
import org.rmj.guanzongroup.gconnect.BuildConfig;
import org.rmj.guanzongroup.gconnect.R;
import org.rmj.guanzongroup.gconnect.Service.GMessagingService;
import org.rmj.guanzongroup.gconnect.ViewModel.VMSplashScreen;

@SuppressLint("CustomSplashScreen")
public class Activity_SplashScreen extends AppCompatActivity {

    private static final String TAG = Activity_SplashScreen.class.getSimpleName();
    private VMSplashScreen mViewModel;
    private LoadDialog poLoad;
    private MessageBox poMessage;
    private DialogDisclosure poDialog;
    private ActivityResultLauncher<String[]> poRequest;
    private TextView txt_Status;
    private TextView txt_Version;
    private LinearProgressIndicator progbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_splash_screen);

        mViewModel = new ViewModelProvider(this).get(VMSplashScreen.class);
        poLoad = new LoadDialog(this);
        poMessage = new MessageBox(this);
        poDialog = new DialogDisclosure(Activity_SplashScreen.this);

        poMessage.initDialog();

        txt_Status = findViewById(R.id.txt_Status);
        txt_Version = findViewById(R.id.txt_Version);
        progbar = findViewById(R.id.progbar);

        txt_Version.setText(BuildConfig.VERSION_NAME);

        if (!isMyServiceRunning()) {
            startService(new Intent(Activity_SplashScreen.this, GMessagingService.class));
        }

        InitializeAppContent();
    }

    private void InitializeAppContent(){
        poRequest = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
            InitializeData();
        });

        String lsMessage = "Guanzon Connect collects and stores your phone number to ensure security on every transaction made within the mobile app. " +
                "This collection enables authentication and verification processes, protecting your account from unauthorized access.";

        poDialog.initDialog(new DialogDisclosure.onDisclosure() {
            @Override
            public void onAccept() {
                poDialog.dismiss();
                poRequest.launch(mViewModel.GetPermissions().toArray(new String[0]));
            }

            @Override
            public void onDecline() {
                poDialog.dismiss();
                finish();
            }
        });

        poDialog.setMessage(lsMessage);
        poDialog.show();
    }

    private void OpenPlayStoreAndExit() {
        String packageName = getPackageName();

        Intent intent = new Intent(
                Intent.ACTION_VIEW,
                Uri.parse("market://details?id=" + packageName)
        );
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            startActivity(new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=" + packageName)
            ));
        }

        finishAffinity(); // closes all activities
    }

    private void InitializeData(){

        mViewModel.CheckInstalledVersion(String.valueOf(BuildConfig.VERSION_CODE), new VMSplashScreen.OnCheckVersion() {

            @Override
            public void OnUpdated() {

                mViewModel.setsAppVrsnCd(String.valueOf(BuildConfig.VERSION_CODE));
                mViewModel.setsAppVrsnNm(BuildConfig.VERSION_NAME);
                mViewModel.InitializeData(new VMSplashScreen.OnInitializeData() {
                    @Override
                    public void OnLoad(String args) {
                        txt_Status.setText("Loading Data");
                    }
                    @Override
                    public void OnProgress(String args, int progress) {
                        txt_Status.setText(args);
                        progbar.setProgress(progress);
                    }
                    @Override
                    public void OnFinished(String args) {
                        Intent loIntent = new Intent(Activity_SplashScreen.this, Activity_Dashboard.class);
                        if(getIntent().hasExtra("notification")){
                            String lsArgs = getIntent().getStringExtra("notification");
                            switch (lsArgs){
                                case "regular":
                                    break;
                                case "mp_order":
                                    String lsOrderIDx = getIntent().getStringExtra("sOrderIDx");
                                    loIntent.putExtra("notification", "mp_order");
                                     loIntent.putExtra("sOrderIDx", lsOrderIDx);
                                    break;
                                case "panalo":
                                    String lsPanaloxx = getIntent().getStringExtra("panalo");
                                    String lsReferNox = getIntent().getStringExtra("sReferNox");
                                    loIntent.putExtra("notification", "panalo");
                                    loIntent.putExtra("panalo", lsPanaloxx);
                                    loIntent.putExtra("sReferNox", lsReferNox);
                                    break;
                                case "promo":
                                    String lsArgument = getIntent().getStringExtra("args");
                                    String lsUrlLinkx = getIntent().getStringExtra("url_link");
                                    loIntent.putExtra("notification", "promo");
                                    loIntent.putExtra("args", lsArgument);
                                    loIntent.putExtra("url_link", lsUrlLinkx);
                                    break;
                                case "review":
                                    String lsListngID = getIntent().getStringExtra("sListngId");
                                    String lnEntryNox = getIntent().getStringExtra("nEntryNox");
                                    loIntent.putExtra("notification", "review");
                                    loIntent.putExtra("sListngId", lsListngID);
                                    loIntent.putExtra("nEntryNox", lnEntryNox);
                                    break;
                            }
                        }
                        startActivity(loIntent);
                        finish();
                    }
                });

            }

            @Override
            public void OnOutdated(String message) {

                poMessage.setIcon(R.drawable.baseline_error_24);
                poMessage.setTitle("Time for Update");
                poMessage.setMessage(message);
                poMessage.setPositiveButton("Okay", new MessageBox.DialogButton() {
                    @Override
                    public void OnButtonClick(View view, AlertDialog dialog) {
                        dialog.dismiss();

                        OpenPlayStoreAndExit();
                    }
                });

                poMessage.show();
            }
        });
    }

    private boolean isMyServiceRunning() {
        ActivityManager manager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
            if (GMessagingService.class.getName().equals(service.service.getClassName())) {
                return true;
            }
        }
        return false;
    }
}