package ro.alynsampmobile.launcher.ui.fragment;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.joom.paranoid.Obfuscate;

import ro.alynsampmobile.launcher.R;
import ro.alynsampmobile.launcher.databinding.FragmentInformationPageBinding;
import ro.alynsampmobile.launcher.utils.SampQuery;
import ro.alynsampmobile.launcher.utils.Utils;

@Obfuscate
public class InformationPageFragment extends Fragment {
    private FragmentInformationPageBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentInformationPageBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Load saved username
        SharedPreferences prefs = requireActivity().getSharedPreferences("samp_settings", Context.MODE_PRIVATE);
        String savedNick = prefs.getString("nick_name", "");
        binding.usernameInput.setText(savedNick);

        // Auto-save username when edited
        binding.usernameInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                requireActivity().getSharedPreferences("samp_settings", Context.MODE_PRIVATE)
                        .edit()
                        .putString("nick_name", s.toString().trim())
                        .apply();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Tampilkan IP:Port tersimpan & buka dialog input IP:Port saat diklik
        updateServerAddressViews();
        View.OnClickListener openServerDialog = v1 -> showServerAddressDialog();
        binding.serverIpText.setOnClickListener(openServerDialog);
        binding.serverAddressText.setOnClickListener(openServerDialog);

        // Query server player count on load
        refreshServerInfo();

        // Refresh button listener
        binding.btnRefreshServer.setOnClickListener(v -> refreshServerInfo());

        // Play button listener
        binding.btnPlay.setOnClickListener(v -> launchGame());

        // Settings button listener
        binding.btnSettings.setOnClickListener(v -> {
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, new SettingsPageFragment())
                    .addToBackStack(null)
                    .commit();
        });

        // Top Up button listener
        binding.btnTopUp.setOnClickListener(v -> openUrl(Utils.web));

        // Social Media buttons listeners
        binding.iconDiscord.setOnClickListener(v -> openUrl(Utils.discord));
        binding.iconInstagram.setOnClickListener(v -> openUrl(Utils.web));
        binding.iconTiktok.setOnClickListener(v -> openUrl(Utils.web));
        binding.iconWhatsapp.setOnClickListener(v -> openUrl(Utils.web));
    }

    private String getServerHost() {
        return requireActivity().getSharedPreferences("samp_server", Context.MODE_PRIVATE)
                .getString("host", Utils.defaultServerHost);
    }

    private int getServerPort() {
        String portStr = requireActivity().getSharedPreferences("samp_server", Context.MODE_PRIVATE)
                .getString("port", String.valueOf(Utils.defaultServerPort));
        try {
            return Integer.parseInt(portStr);
        } catch (NumberFormatException e) {
            return Utils.defaultServerPort;
        }
    }

    private void updateServerAddressViews() {
        if (binding == null) return;
        String host = getServerHost();
        String addr = host.isEmpty() ? "Server belum diatur" : host + ":" + getServerPort();
        binding.serverIpText.setText(addr);
        binding.serverAddressText.setText(addr);
    }

    private void showServerAddressDialog() {
        EditText input = new EditText(requireContext());
        input.setSingleLine(true);
        input.setHint("Contoh: 123.45.67.89:7777");
        String savedHost = getServerHost();
        input.setText(savedHost.isEmpty() ? "" : savedHost + ":" + getServerPort());

        new AlertDialog.Builder(requireContext())
                .setTitle("Masukkan IP & Port Server")
                .setView(input)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String raw = input.getText().toString().trim();
                    if (raw.isEmpty()) {
                        Toast.makeText(requireContext(), "IP tidak boleh kosong!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String host = raw;
                    int port = 7777;
                    int colon = raw.lastIndexOf(':');
                    if (colon >= 0) {
                        if (colon == 0 || colon == raw.length() - 1) {
                            Toast.makeText(requireContext(), "IP atau Port tidak valid!", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        host = raw.substring(0, colon).trim();
                        try {
                            port = Integer.parseInt(raw.substring(colon + 1).trim());
                        } catch (NumberFormatException e) {
                            Toast.makeText(requireContext(), "Port tidak valid!", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }
                    if (host.isEmpty() || port < 1 || port > 65535) {
                        Toast.makeText(requireContext(), "IP atau Port tidak valid!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    requireActivity().getSharedPreferences("samp_server", Context.MODE_PRIVATE)
                            .edit()
                            .putString("host", host)
                            .putString("port", String.valueOf(port))
                            .apply();
                    updateServerAddressViews();
                    refreshServerInfo();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void refreshServerInfo() {
        if (binding == null) return;
        String host = getServerHost();
        if (host.isEmpty()) {
            binding.onlinePlayersCount.setText("Server belum diatur");
            return;
        }
        binding.onlinePlayersCount.setText("Loading...");
        int port = getServerPort();
        new Thread(() -> {
            SampQuery sampQuery = new SampQuery(host, port);
            try {
                if (sampQuery.isOnline()) {
                    String[] infos = sampQuery.getInfo();
                    if (infos == null || infos.length < 3) {
                        throw new IllegalStateException("Server returned an invalid query response");
                    }
                    String players = infos[1];
                    String maxplayers = infos[2];
                    if (isAdded() && getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            if (binding != null) {
                                binding.onlinePlayersCount.setText(players + "/" + maxplayers);
                            }
                        });
                    }
                } else {
                    if (isAdded() && getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            if (binding != null) {
                                binding.onlinePlayersCount.setText("Offline");
                            }
                        });
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                if (isAdded() && getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (binding != null) {
                            binding.onlinePlayersCount.setText("Unavailable");
                        }
                    });
                }
            } finally {
                sampQuery.close();
            }
        }).start();
    }

    private void launchGame() {
        String nickname = binding.usernameInput.getText().toString().trim();
        if (nickname.isEmpty()) {
            Toast.makeText(requireContext(), "Please enter Username / UCP first!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (nickname.length() > 24) {
            Toast.makeText(requireContext(), "Username cannot exceed 24 characters!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (getServerHost().isEmpty()) {
            Toast.makeText(requireContext(), "Atur alamat server terlebih dahulu!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Utils.isOnline(requireActivity())) {
            Toast.makeText(requireContext(), "No internet connection!", Toast.LENGTH_SHORT).show();
            return;
        }

        Utils.checkAppStatus(available -> {
            if (!isAdded() || binding == null) return;
            if (!available) {
                Utils.showAppStatusWarning(requireActivity());
                return;
            }
            startGame(nickname);
        });
    }

    private void startGame(String nickname) {
        // Save settings prefs
        requireActivity().getSharedPreferences("samp_settings", Context.MODE_PRIVATE)
                .edit()
                .putString("nick_name", nickname)
                .putBoolean("offline_mode", false)
                .apply();

        // Save server settings prefs
        SharedPreferences.Editor edit = requireActivity().getSharedPreferences("samp_server", Context.MODE_PRIVATE).edit();
        edit.putString("host", getServerHost());
        edit.putString("port", String.valueOf(getServerPort()));
        edit.apply();

        Utils.saveSettings(requireContext());

        // Start game
        try {
            Intent intent = new Intent(requireActivity(), ro.alynsampmobile.game.SAMP.class);
            intent.putExtra("extra_check", "alynsampmobile1337");
            startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(requireContext(), "Failed to start game: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void openUrl(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
