package com.brightcove.player.captioning;

import com.brightcove.player.model.Block;
import com.brightcove.player.model.Span;
import com.brightcove.player.util.NumberUtil;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes2.dex */
public class BrightcoveClosedCaption extends Block {
    private String caption;
    private List<List<Span>> lines;

    public BrightcoveClosedCaption() {
    }

    @Deprecated
    public BrightcoveClosedCaption(int i, int i2, List<List<Span>> list) {
        this.beginTime = Integer.valueOf(i);
        this.endTime = Integer.valueOf(i2);
        this.lines = list;
        this.beginTimeLong = i;
        this.endTimeLong = i2;
    }

    public BrightcoveClosedCaption(long j, long j2, List<List<Span>> list) {
        this.beginTimeLong = j;
        this.endTimeLong = j2;
        this.lines = list;
        this.beginTime = Integer.valueOf(NumberUtil.safeLongToInt(j));
        this.endTime = Integer.valueOf(NumberUtil.safeLongToInt(j2));
    }

    @Deprecated
    public BrightcoveClosedCaption(int i, int i2, String str) {
        this.beginTime = Integer.valueOf(i);
        this.endTime = Integer.valueOf(i2);
        this.caption = str;
        this.beginTimeLong = i;
        this.endTimeLong = i2;
    }

    public BrightcoveClosedCaption(long j, long j2, String str) {
        this.beginTimeLong = j;
        this.endTimeLong = j2;
        this.caption = str;
        this.beginTime = Integer.valueOf(NumberUtil.safeLongToInt(j));
        this.endTime = Integer.valueOf(NumberUtil.safeLongToInt(j2));
    }

    public List<List<Span>> getLines() {
        return this.lines;
    }

    public void setLines(List<List<Span>> list) {
        this.lines = list;
    }

    public String getCaption() {
        return this.caption;
    }

    @Deprecated
    public ArrayList<Integer> getTimeRange() {
        ArrayList<Integer> arrayList = new ArrayList<>();
        int iCeil = (int) Math.ceil(this.endTime.intValue() / 1000.0d);
        for (int iFloor = (int) Math.floor(this.beginTime.intValue() / 1000.0d); iFloor < iCeil; iFloor++) {
            arrayList.add(Integer.valueOf(iFloor));
        }
        return arrayList;
    }

    public ArrayList<Long> getTimeRangeLong() {
        ArrayList<Long> arrayList = new ArrayList<>();
        long jCeil = (long) Math.ceil(this.endTimeLong / 1000.0d);
        for (long jFloor = (long) Math.floor(this.beginTimeLong / 1000.0d); jFloor < jCeil; jFloor++) {
            arrayList.add(Long.valueOf(jFloor));
        }
        return arrayList;
    }
}
