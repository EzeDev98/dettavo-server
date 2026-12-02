package com.dettavo.feature.export.service;

import com.dettavo.config.ApplicationProperties;
import com.dettavo.feature.export.dto.request.ExportPlan;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

@Component
@RequiredArgsConstructor
public class FilterGraphBuilder {

    private static final int SAMPLE_RATE = 48_000;

    private final ApplicationProperties properties;

    public String build(ExportPlan plan) {
        ExportPlan.Video video = plan.video();
        double fadeSeconds = properties.export().audioFadeMs() / 1000.0;
        double overlap = fadeSeconds / 2;
        List<ExportPlan.Segment> segments = plan.segments();
        int last = segments.size() - 1;
        StringBuilder graph = new StringBuilder();
        StringBuilder videoInputs = new StringBuilder();

        for (int index = 0; index <= last; index++) {
            ExportPlan.Segment segment = segments.get(index);
            ExportPlan.Input input = plan.inputs().get(segment.inputIndex());
            String start = number(segment.startSeconds());
            String end = number(segment.endSeconds());
            double duration = segment.durationSeconds();

            if (video != null) {
                String size = video.width() + ":" + video.height();
                if (input.hasVideo()) {
                    graph.append('[').append(segment.inputIndex()).append(":v:0]")
                            .append("fps=").append(number(video.framesPerSecond()))
                            .append(",trim=start=").append(start).append(":end=").append(end)
                            .append(",setpts=PTS-STARTPTS")
                            .append(",scale=").append(size).append(":force_original_aspect_ratio=decrease")
                            .append(",pad=").append(size).append(":(ow-iw)/2:(oh-ih)/2")
                            .append(",setsar=1,format=yuv420p");
                } else {
                    graph.append("color=c=black:s=").append(video.width()).append('x').append(video.height())
                            .append(":r=").append(number(video.framesPerSecond()))
                            .append(":d=").append(number(duration))
                            .append(",format=yuv420p,setsar=1");
                }
                graph.append("[v").append(index).append("];\n");
                videoInputs.append("[v").append(index).append(']');
            }

            // A cut inside one clip is crossfaded: each side reaches half a fade past the join, so the two overlap.
            boolean crossfadeIn = crossfaded(segments, index - 1, overlap);
            boolean crossfadeOut = crossfaded(segments, index, overlap);
            double audioStart = segment.startSeconds() - (crossfadeIn ? overlap : 0);
            double audioEnd = segment.endSeconds() + (crossfadeOut ? overlap : 0);
            // A join between two clips has nothing to overlap, so it keeps its fades; a short segment gets two halves.
            double fade = Math.min(fadeSeconds, duration / 2);
            graph.append('[').append(segment.inputIndex()).append(":a:0]")
                    .append("atrim=start=").append(number(audioStart)).append(":end=").append(number(audioEnd))
                    .append(",asetpts=PTS-STARTPTS")
                    .append(",aresample=").append(SAMPLE_RATE)
                    .append(",aformat=channel_layouts=stereo");
            if (index > 0 && !crossfadeIn) {
                graph.append(",afade=t=in:st=0:d=").append(number(fade));
            }
            if (index < last && !crossfadeOut) {
                graph.append(",afade=t=out:st=").append(number(audioEnd - audioStart - fade)).append(":d=").append(number(fade));
            }
            graph.append("[a").append(index).append("];\n");
        }

        if (video != null) {
            graph.append(videoInputs).append("concat=n=").append(segments.size()).append(":v=1:a=0[vout];\n");
        }
        graph.append(joined(graph, segments, 0, last, overlap)).append("anull[aout]\n");
        return graph.toString();
    }

    /** Joins the audio of segments first..last and returns the label of the result. Halves are joined first, so the graph stays shallow. */
    private static String joined(StringBuilder graph, List<ExportPlan.Segment> segments, int first, int last, double overlap) {
        if (first == last) {
            return "[a" + first + "]";
        }
        int middle = (first + last) / 2;
        String left = joined(graph, segments, first, middle, overlap);
        String right = joined(graph, segments, middle + 1, last, overlap);
        String label = "[j" + first + "_" + last + "]";
        graph.append(left).append(right)
                .append(crossfaded(segments, middle, overlap)
                        ? "acrossfade=d=" + number(overlap * 2) + ":c1=qsin:c2=qsin"
                        : "concat=n=2:v=0:a=1")
                .append(label).append(";\n");
        return label;
    }

    /** Whether the join after segment index is a cut inside one clip, where both sides have audio to overlap. */
    private static boolean crossfaded(List<ExportPlan.Segment> segments, int index, double overlap) {
        if (overlap <= 0 || index < 0 || index + 1 >= segments.size()) {
            return false;
        }
        ExportPlan.Segment before = segments.get(index);
        ExportPlan.Segment after = segments.get(index + 1);
        return before.clipId().equals(after.clipId()) && after.startSeconds() - overlap >= 0;
    }

    static String number(double value) {
        return String.format(Locale.ROOT, "%.3f", value);
    }
}
