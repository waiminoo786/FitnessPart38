package com.brightcove.player.captioning;

import android.util.Log;
import com.brightcove.player.model.Region;
import com.brightcove.player.model.StyledElement;
import com.brightcove.player.model.WebVTTDocument;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* loaded from: classes2.dex */
public class WebVTTParser {
    private static final String BR_TAG = "<br>";
    private static final String CENTER = "center";
    private static final String END = "end";
    private static final String LEFT = "left";
    private static final String RIGHT = "right";
    private static final String RUBY_TEXT = "<rt>(.*?)</rt>";
    private static final String START = "start";
    private static final String TAG = "WebVTTParser";
    private static final String UNCLOSED_FINAL_RUBY_TEXT = "<rt>(.*?)(</ruby>)";
    private static final Pattern CUE_HEADER = Pattern.compile("^(\\S+)\\s+-->\\s+(\\S+)(.*)?$");
    private static final Pattern WEBVTT_TIMESTAMP = Pattern.compile("(\\d+:)?[0-5]\\d:[0-5]\\d\\.\\d{3}");
    private static final Pattern CUE_SETTING = Pattern.compile("\\s+(\\S+):(\\S+)");
    private static final Pattern LINE_CUE_SETTING_VALUE = Pattern.compile("([\\S&&[^,]]+),?(\\S+)?");
    private static final Pattern POSITION_CUE_SETTING_VALUE = Pattern.compile("([\\S&&[^,]]+),?(\\S+)?");
    private static final Pattern BREAK_TAG_AT_EOL = Pattern.compile(".*<(br|BR)[ \\t]*?/?[ \\t]*?>[ \\t]*?$");

    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue
    java.lang.NullPointerException: Cannot invoke "java.util.List.iterator()" because the return value of "jadx.core.dex.visitors.regions.SwitchOverStringVisitor$SwitchData.getNewCases()" is null
    	at jadx.core.dex.visitors.regions.SwitchOverStringVisitor.restoreSwitchOverString(SwitchOverStringVisitor.java:109)
    	at jadx.core.dex.visitors.regions.SwitchOverStringVisitor.visitRegion(SwitchOverStringVisitor.java:66)
    	at jadx.core.dex.visitors.regions.DepthRegionTraversal.traverseIterativeStepInternal(DepthRegionTraversal.java:77)
    	at jadx.core.dex.visitors.regions.DepthRegionTraversal.traverseIterativeStepInternal(DepthRegionTraversal.java:82)
     */
    public static WebVTTDocument parse(InputStream inputStream, String str) throws IOException, NumberFormatException {
        String line;
        ArrayList arrayList = new ArrayList();
        HashMap map = new HashMap();
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, str));
        String line2 = bufferedReader.readLine();
        if (line2 == null) {
            throw new IOException("Expected WEBVTT. Got null");
        }
        int i = 1;
        if (line2.startsWith("\ufeff")) {
            Log.w(TAG, "BOMs in UTF-8 files are not necessary or recommended.  Please remove.");
            line2 = line2.substring(1);
        }
        if (!line2.startsWith("WEBVTT")) {
            throw new IOException("Expected WEBVTT. Got " + line2);
        }
        do {
            line = bufferedReader.readLine();
            if (line == null) {
                throw new IOException("Expected an empty line after webvtt header");
            }
        } while (!line.isEmpty());
        while (true) {
            String line3 = bufferedReader.readLine();
            if (line3 != null) {
                Matcher matcher = CUE_HEADER.matcher(line3);
                if (matcher.find()) {
                    long timestamp = parseTimestamp(matcher.group(i));
                    long timestamp2 = parseTimestamp(matcher.group(2));
                    Map<String, String> settings = parseSettings(matcher.group(3));
                    StringBuilder sb = new StringBuilder();
                    boolean zShouldAppendLineBreakTag = false;
                    while (true) {
                        String line4 = bufferedReader.readLine();
                        if (line4 != null && !line4.isEmpty()) {
                            if (sb.length() > 0 && zShouldAppendLineBreakTag) {
                                sb.append(BR_TAG);
                            }
                            zShouldAppendLineBreakTag = shouldAppendLineBreakTag(line4);
                            sb.append(line4.trim());
                        }
                    }
                    BrightcoveClosedCaption brightcoveClosedCaption = new BrightcoveClosedCaption(timestamp, timestamp2, fixRubyText(sb.toString()));
                    Region region = null;
                    for (Map.Entry<String, String> entry : settings.entrySet()) {
                        if (entry.getKey().equals("align")) {
                            StyledElement.TextAlign textAlign = StyledElement.TextAlign.UNDEFINED;
                            String value = entry.getValue();
                            value.hashCode();
                            switch (value.hashCode()) {
                                case -1364013995:
                                    if (value.equals("center")) {
                                        break;
                                    }
                                    break;
                                case -1074341483:
                                    if (value.equals("middle")) {
                                        break;
                                    }
                                    break;
                                case 100571:
                                    if (value.equals("end")) {
                                        break;
                                    }
                                    break;
                                case 3317767:
                                    if (value.equals("left")) {
                                        break;
                                    }
                                    break;
                                case 108511772:
                                    if (value.equals("right")) {
                                        break;
                                    }
                                    break;
                                case 109757538:
                                    if (value.equals("start")) {
                                        break;
                                    }
                                    break;
                            }
                            /*  JADX ERROR: Method code generation error
                                java.lang.NullPointerException: Switch insn not found in header
                                	at java.base/java.util.Objects.requireNonNull(Unknown Source)
                                	at jadx.core.codegen.RegionGen.makeSwitch(RegionGen.java:246)
                                	at jadx.core.dex.regions.SwitchRegion.generate(SwitchRegion.java:84)
                                	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:66)
                                	at jadx.core.dex.regions.Region.generate(Region.java:35)
                                	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:66)
                                	at jadx.core.codegen.RegionGen.makeRegionIndent(RegionGen.java:83)
                                	at jadx.core.codegen.RegionGen.makeIf(RegionGen.java:126)
                                	at jadx.core.dex.regions.conditions.IfRegion.generate(IfRegion.java:90)
                                	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:66)
                                	at jadx.core.dex.regions.Region.generate(Region.java:35)
                                	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:66)
                                	at jadx.core.codegen.RegionGen.makeRegionIndent(RegionGen.java:83)
                                	at jadx.core.codegen.RegionGen.makeLoop(RegionGen.java:207)
                                	at jadx.core.dex.regions.loops.LoopRegion.generate(LoopRegion.java:171)
                                	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:66)
                                	at jadx.core.dex.regions.Region.generate(Region.java:35)
                                	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:66)
                                	at jadx.core.codegen.RegionGen.makeRegionIndent(RegionGen.java:83)
                                	at jadx.core.codegen.RegionGen.makeIf(RegionGen.java:126)
                                	at jadx.core.dex.regions.conditions.IfRegion.generate(IfRegion.java:90)
                                	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:66)
                                	at jadx.core.dex.regions.Region.generate(Region.java:35)
                                	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:66)
                                	at jadx.core.codegen.RegionGen.makeRegionIndent(RegionGen.java:83)
                                	at jadx.core.codegen.RegionGen.makeIf(RegionGen.java:126)
                                	at jadx.core.dex.regions.conditions.IfRegion.generate(IfRegion.java:90)
                                	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:66)
                                	at jadx.core.dex.regions.Region.generate(Region.java:35)
                                	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:66)
                                	at jadx.core.codegen.RegionGen.makeRegionIndent(RegionGen.java:83)
                                	at jadx.core.codegen.RegionGen.makeLoop(RegionGen.java:175)
                                	at jadx.core.dex.regions.loops.LoopRegion.generate(LoopRegion.java:171)
                                	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:66)
                                	at jadx.core.dex.regions.Region.generate(Region.java:35)
                                	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:66)
                                	at jadx.core.dex.regions.Region.generate(Region.java:35)
                                	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:66)
                                	at jadx.core.dex.regions.Region.generate(Region.java:35)
                                	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:66)
                                	at jadx.core.dex.regions.Region.generate(Region.java:35)
                                	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:66)
                                	at jadx.core.dex.regions.Region.generate(Region.java:35)
                                	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:66)
                                	at jadx.core.codegen.MethodGen.addRegionInsns(MethodGen.java:298)
                                	at jadx.core.codegen.MethodGen.addInstructions(MethodGen.java:277)
                                	at jadx.core.codegen.ClassGen.addMethodCode(ClassGen.java:410)
                                	at jadx.core.codegen.ClassGen.addMethod(ClassGen.java:335)
                                	at jadx.core.codegen.ClassGen.lambda$addInnerClsAndMethods$2(ClassGen.java:301)
                                	at java.base/java.util.stream.ForEachOps$ForEachOp$OfRef.accept(Unknown Source)
                                	at java.base/java.util.ArrayList.forEach(Unknown Source)
                                	at java.base/java.util.stream.SortedOps$RefSortingSink.end(Unknown Source)
                                	at java.base/java.util.stream.Sink$ChainedReference.end(Unknown Source)
                                	at java.base/java.util.stream.ReferencePipeline$7$1FlatMap.end(Unknown Source)
                                	at java.base/java.util.stream.AbstractPipeline.copyInto(Unknown Source)
                                	at java.base/java.util.stream.AbstractPipeline.wrapAndCopyInto(Unknown Source)
                                	at java.base/java.util.stream.ForEachOps$ForEachOp.evaluateSequential(Unknown Source)
                                	at java.base/java.util.stream.ForEachOps$ForEachOp$OfRef.evaluateSequential(Unknown Source)
                                	at java.base/java.util.stream.AbstractPipeline.evaluate(Unknown Source)
                                	at java.base/java.util.stream.ReferencePipeline.forEach(Unknown Source)
                                	at jadx.core.codegen.ClassGen.addInnerClsAndMethods(ClassGen.java:297)
                                	at jadx.core.codegen.ClassGen.addClassBody(ClassGen.java:286)
                                	at jadx.core.codegen.ClassGen.addClassBody(ClassGen.java:270)
                                	at jadx.core.codegen.ClassGen.addClassCode(ClassGen.java:161)
                                	at jadx.core.codegen.ClassGen.makeClass(ClassGen.java:103)
                                	at jadx.core.codegen.CodeGen.wrapCodeGen(CodeGen.java:45)
                                	at jadx.core.codegen.CodeGen.generateJavaCode(CodeGen.java:34)
                                	at jadx.core.codegen.CodeGen.generate(CodeGen.java:22)
                                	at jadx.core.ProcessClass.process(ProcessClass.java:79)
                                	at jadx.core.ProcessClass.generateCode(ProcessClass.java:117)
                                	at jadx.core.dex.nodes.ClassNode.generateClassCode(ClassNode.java:401)
                                	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:389)
                                	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:339)
                                */
                            /*
                                Method dump skipped, instructions count: 784
                                To view this dump change 'Code comments level' option to 'DEBUG'
                            */
                            throw new UnsupportedOperationException("Method not decompiled: com.brightcove.player.captioning.WebVTTParser.parse(java.io.InputStream, java.lang.String):com.brightcove.player.model.WebVTTDocument");
                        }

                        private static Map<String, String> parseSettings(String str) {
                            HashMap map = new HashMap();
                            Matcher matcher = CUE_SETTING.matcher(str);
                            while (matcher.find()) {
                                map.put(matcher.group(1), matcher.group(2));
                            }
                            return map;
                        }

                        private static long parseTimestamp(String str) throws NumberFormatException {
                            if (!WEBVTT_TIMESTAMP.matcher(str).find()) {
                                throw new NumberFormatException("has invalid format");
                            }
                            String[] strArrSplit = str.split("\\.", 2);
                            long j = 0;
                            for (String str2 : strArrSplit[0].split(":")) {
                                j = (j * 60) + Long.parseLong(str2);
                            }
                            return (j * 1000) + Long.parseLong(strArrSplit[1]);
                        }

                        private static LineCueSettingValue parseLineCueSettingValue(String str) {
                            Matcher matcher = LINE_CUE_SETTING_VALUE.matcher(str);
                            if (matcher.find()) {
                                return new LineCueSettingValue(matcher.group(1), matcher.group(2));
                            }
                            return null;
                        }

                        private static PositionCueSettingValue parsePositionCueSettingValue(String str) {
                            Matcher matcher = POSITION_CUE_SETTING_VALUE.matcher(str);
                            if (matcher.find()) {
                                return new PositionCueSettingValue(matcher.group(1), matcher.group(2));
                            }
                            return null;
                        }

                        private static boolean shouldAppendLineBreakTag(String str) {
                            return !BREAK_TAG_AT_EOL.matcher(str).find();
                        }

                        private static String fixRubyText(String str) {
                            return str.replaceAll(RUBY_TEXT, " ($1) ").replaceAll(UNCLOSED_FINAL_RUBY_TEXT, " ($1) $2");
                        }
                    }
