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
 * Represents a snapshot of speed test progress for either download or upload.
 */
public class SpeedProgress {

    public enum Type { DOWNLOAD, UPLOAD }

    private final Type type;
    private final long bytesTransferred;
    private final long elapsedMillis;
    private final double instantaneousMbps;
    private final double averageMbps;
    private final int percent;

    public SpeedProgress(Type type,
                         long bytesTransferred,
                         long elapsedMillis,
                         double instantaneousMbps,
                         double averageMbps,
                         int percent) {
        this.type = type;
        this.bytesTransferred = bytesTransferred;
        this.elapsedMillis = elapsedMillis;
        this.instantaneousMbps = instantaneousMbps;
        this.averageMbps = averageMbps;
        this.percent = percent;
    }

    public Type getType() { return type; }
    public long getBytesTransferred() { return bytesTransferred; }
    public long getElapsedMillis() { return elapsedMillis; }
    public double getInstantaneousMbps() { return instantaneousMbps; }
    public double getAverageMbps() { return averageMbps; }
    public int getPercent() { return percent; }
}