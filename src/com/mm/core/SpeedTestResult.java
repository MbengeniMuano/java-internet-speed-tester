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

/**
 * Holds the final results of speed tests.
 */
public class SpeedTestResult {
    private final double downloadMbps;
    private final double uploadMbps;
    private final long downloadBytes;
    private final long uploadBytes;
    private final long downloadDurationMillis;
    private final long uploadDurationMillis;

    public SpeedTestResult(double downloadMbps,
                           double uploadMbps,
                           long downloadBytes,
                           long uploadBytes,
                           long downloadDurationMillis,
                           long uploadDurationMillis) {
        this.downloadMbps = downloadMbps;
        this.uploadMbps = uploadMbps;
        this.downloadBytes = downloadBytes;
        this.uploadBytes = uploadBytes;
        this.downloadDurationMillis = downloadDurationMillis;
        this.uploadDurationMillis = uploadDurationMillis;
    }

    public double getDownloadMbps() { return downloadMbps; }
    public double getUploadMbps() { return uploadMbps; }
    public long getDownloadBytes() { return downloadBytes; }
    public long getUploadBytes() { return uploadBytes; }
    public long getDownloadDurationMillis() { return downloadDurationMillis; }
    public long getUploadDurationMillis() { return uploadDurationMillis; }
}