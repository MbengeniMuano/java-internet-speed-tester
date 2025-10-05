/*
 MIT License 
 
 Copyright (c) ${year}  mbengeni muano 
 
 Permission is hereby granted, free of charge, to any person obtaining a copy 
 of this software and associated documentation files (the "Software"), to deal 
 in the Software without restriction, including without limitation the rights 
 to use, copy, modify, merge, publish, distribute, sublicense, and/or sell 
 copies of the Software, and to permit persons to whom the Software is 
 furnished to do so, subject to the following conditions: 
 
 The above copyright notice and this permission notice shall be included in all 
 copies or substantial portions of the Software. 
 
 THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR 
 IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, 
 FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE 
 AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER 
 LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, 
 OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE 
 SOFTWARE. 
 */

package com.mm.ui;

import com.mm.core.*;

import javax.swing.*;
import java.awt.*;
import java.text.DecimalFormat;

/**
 * Main application frame providing controls and real-time speed display.
 */
public class MainFrame extends JFrame implements ProgressListener {
    private final JLabel statusLabel = new JLabel("Idle");
    private final JProgressBar progressBar = new JProgressBar(0, 100);
    private final JLabel downloadLabel = new JLabel("Download: - Mbps");
    private final JLabel uploadLabel = new JLabel("Upload: - Mbps");
    private final JButton startButton = new JButton("Start Test");
    private final JButton cancelButton = new JButton("Cancel");
    private final JTextArea resultArea = new JTextArea(6, 40);
    private final DecimalFormat df = new DecimalFormat("0.00");

    private volatile CancelToken token;

    public MainFrame() {
        super("Internet Speed Tester");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(520, 360);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        progressBar.setStringPainted(true);
        resultArea.setEditable(false);
        resultArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        JPanel top = new JPanel(new GridLayout(2, 2, 8, 8));
        top.add(downloadLabel);
        top.add(uploadLabel);
        top.add(statusLabel);
        top.add(progressBar);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(startButton);
        controls.add(cancelButton);
        cancelButton.setEnabled(false);

        add(top, BorderLayout.NORTH);
        add(controls, BorderLayout.CENTER);
        add(new JScrollPane(resultArea), BorderLayout.SOUTH);

        startButton.addActionListener(e -> startTest());
        cancelButton.addActionListener(e -> cancelTest());
    }

    private void startTest() {
        startButton.setEnabled(false);
        cancelButton.setEnabled(true);
        statusLabel.setText("Preparing...");
        progressBar.setValue(0);
        downloadLabel.setText("Download: - Mbps");
        uploadLabel.setText("Upload: - Mbps");
        resultArea.setText("");

        token = new CancelToken();
        SpeedTester tester = new SpeedTester();
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                try {
                    statusLabel.setText("Running download and upload tests...");
                    SpeedTestResult result = tester.runSpeedTest(8000, 8000, MainFrame.this, token);
                    SwingUtilities.invokeLater(() -> showResult(result));
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> {
                        statusLabel.setText("Error: " + ex.getMessage());
                        startButton.setEnabled(true);
                        cancelButton.setEnabled(false);
                    });
                }
                return null;
            }
        };
        worker.execute();
    }

    private void cancelTest() {
        if (token != null) token.cancel();
        statusLabel.setText("Cancelling...");
    }

    private void showResult(SpeedTestResult result) {
        statusLabel.setText("Completed");
        progressBar.setValue(100);
        startButton.setEnabled(true);
        cancelButton.setEnabled(false);

        String text = String.format(
                "Download: %s Mbps\nUpload: %s Mbps\nDownloaded: %d MB in %d s\nUploaded: %d MB in %d s\n",
                df.format(result.getDownloadMbps()),
                df.format(result.getUploadMbps()),
                result.getDownloadBytes() / (1024 * 1024),
                result.getDownloadDurationMillis() / 1000,
                result.getUploadBytes() / (1024 * 1024),
                result.getUploadDurationMillis() / 1000
        );
        resultArea.setText(text);
    }

    @Override
    public void onProgress(SpeedProgress progress) {
        SwingUtilities.invokeLater(() -> {
            progressBar.setValue(progress.getPercent());
            if (progress.getType() == SpeedProgress.Type.DOWNLOAD) {
                downloadLabel.setText("Download: " + df.format(progress.getAverageMbps()) + " Mbps");
                statusLabel.setText("Downloading: " + df.format(progress.getInstantaneousMbps()) + " Mbps");
            } else {
                uploadLabel.setText("Upload: " + df.format(progress.getAverageMbps()) + " Mbps");
                statusLabel.setText("Uploading: " + df.format(progress.getInstantaneousMbps()) + " Mbps");
            }
        });
    }
}