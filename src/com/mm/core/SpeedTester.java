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

package com.mm.core;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.SecureRandom;

/**
 * Runs download and upload speed tests with progress reporting.
 */
public class SpeedTester {
    private final String downloadUrl;
    private final String uploadUrl;
    private final String fallbackDownloadUrl = "http://speedtest.tele2.net/100MB.zip";

    public SpeedTester() {
        this("https://speed.hetzner.de/100MB.bin", "https://httpbin.org/post");
    }

    public SpeedTester(String downloadUrl, String uploadUrl) {
        this.downloadUrl = downloadUrl;
        this.uploadUrl = uploadUrl;
    }

    /**
     * Runs download and upload tests sequentially for the provided durations.
     * @param downloadMillis duration for download test in milliseconds
     * @param uploadMillis duration for upload test in milliseconds
     * @param listener progress listener for UI updates
     * @param cancelToken token to allow cancellation
     * @return final aggregated result
     * @throws Exception on network errors
     */
    public SpeedTestResult runSpeedTest(long downloadMillis,
                                        long uploadMillis,
                                        ProgressListener listener,
                                        CancelToken cancelToken) throws Exception {
        DownloadStats dStats = runDownload(downloadMillis, listener, cancelToken);
        UploadStats uStats = runUpload(uploadMillis, listener, cancelToken);
        double dAvgMbps = mbps(dStats.totalBytes, dStats.elapsedMillis);
        double uAvgMbps = mbps(uStats.totalBytes, uStats.elapsedMillis);
        return new SpeedTestResult(dAvgMbps, uAvgMbps,
                dStats.totalBytes, uStats.totalBytes,
                dStats.elapsedMillis, uStats.elapsedMillis);
    }

    private static class DownloadStats { long totalBytes; long elapsedMillis; }
    private static class UploadStats { long totalBytes; long elapsedMillis; }

    private DownloadStats runDownload(long maxMillis, ProgressListener listener, CancelToken token) throws Exception {
        DownloadStats stats = doDownload(downloadUrl, maxMillis, listener, token);
        if (stats.totalBytes == 0 && !token.isCancelled()) {
            try {
                stats = doDownload(fallbackDownloadUrl, maxMillis, listener, token);
            } catch (Exception ignore) { }
        }
        return stats;
    }

    private DownloadStats doDownload(String url, long maxMillis, ProgressListener listener, CancelToken token) throws Exception {
        long start = System.nanoTime();
        long lastReport = start;
        long lastBytes = 0;
        long bytes = 0;
        byte[] buf = new byte[64 * 1024];

        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        NetUtil.maybeTrustAll(conn);
        conn.setRequestProperty("Cache-Control", "no-cache");
        conn.setRequestProperty("User-Agent", "MM-SpeedTester/1.0");
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(15000);
        conn.connect();
        try (InputStream is = new BufferedInputStream(conn.getInputStream())) {
            int read;
            while (!token.isCancelled() && (read = is.read(buf)) != -1) {
                bytes += read;
                long now = System.nanoTime();
                long elapsedMs = (now - start) / 1_000_000;
                long sinceLastMs = (now - lastReport) / 1_000_000;
                if (sinceLastMs >= 200) {
                    long delta = bytes - lastBytes;
                    double inst = mbps(delta, sinceLastMs);
                    double avg = mbps(bytes, elapsedMs);
                    int percent = (int) Math.min(100, (elapsedMs * 100.0 / maxMillis));
                    listener.onProgress(new SpeedProgress(SpeedProgress.Type.DOWNLOAD, bytes, elapsedMs, inst, avg, percent));
                    lastReport = now;
                    lastBytes = bytes;
                }
                if (elapsedMs >= maxMillis) break;
            }
        } finally {
            conn.disconnect();
        }
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;
        DownloadStats stats = new DownloadStats();
        stats.totalBytes = bytes;
        stats.elapsedMillis = Math.max(elapsedMs, 1);
        // final progress report
        double avg = mbps(bytes, stats.elapsedMillis);
        listener.onProgress(new SpeedProgress(SpeedProgress.Type.DOWNLOAD, bytes, stats.elapsedMillis, avg, avg, 100));
        return stats;
    }

    private UploadStats runUpload(long maxMillis, ProgressListener listener, CancelToken token) throws Exception {
        long start = System.nanoTime();
        long lastReport = start;
        long lastBytes = 0;
        long bytes = 0;
        byte[] buf = new byte[64 * 1024];
        new SecureRandom().nextBytes(buf);

        HttpURLConnection conn = (HttpURLConnection) new URL(uploadUrl).openConnection();
        NetUtil.maybeTrustAll(conn);
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setUseCaches(false);
        conn.setRequestProperty("User-Agent", "MM-SpeedTester/1.0");
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(15000);
        // Use chunked streaming to avoid needing a fixed content length
        conn.setChunkedStreamingMode(64 * 1024);
        conn.setRequestProperty("Content-Type", "application/octet-stream");
        conn.connect();
        try (OutputStream os = new BufferedOutputStream(conn.getOutputStream())) {
            while (!token.isCancelled()) {
                os.write(buf);
                bytes += buf.length;
                long now = System.nanoTime();
                long elapsedMs = (now - start) / 1_000_000;
                long sinceLastMs = (now - lastReport) / 1_000_000;
                if (sinceLastMs >= 200) {
                    long delta = bytes - lastBytes;
                    double inst = mbps(delta, sinceLastMs);
                    double avg = mbps(bytes, elapsedMs);
                    int percent = (int) Math.min(100, (elapsedMs * 100.0 / maxMillis));
                    listener.onProgress(new SpeedProgress(SpeedProgress.Type.UPLOAD, bytes, elapsedMs, inst, avg, percent));
                    lastReport = now;
                    lastBytes = bytes;
                }
                if (elapsedMs >= maxMillis) break;
            }
            os.flush();
        } finally {
            // read server response to finish the request
            try (InputStream is = conn.getInputStream()) {
                while (is.read(new byte[4096]) != -1) { /* discard */ }
            } catch (Exception ignore) { }
            conn.disconnect();
        }
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;
        UploadStats stats = new UploadStats();
        stats.totalBytes = bytes;
        stats.elapsedMillis = Math.max(elapsedMs, 1);
        double avg = mbps(bytes, stats.elapsedMillis);
        listener.onProgress(new SpeedProgress(SpeedProgress.Type.UPLOAD, bytes, stats.elapsedMillis, avg, avg, 100));
        return stats;
    }

    private static double mbps(long bytes, long millis) {
        if (millis <= 0) return 0.0;
        double bits = bytes * 8.0;
        double seconds = millis / 1000.0;
        return (bits / seconds) / 1_000_000.0; // megabits per second
    }
}