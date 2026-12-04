package com.dettavo.common.process;

import java.util.List;
import java.util.Map;

/** The native tools, encoders and speech model found on this machine, and what is missing. */
public record ToolInventory(Tool ffmpeg,
                            Tool ffprobe,
                            Tool whisperCli,
                            boolean ffmpegSevenOrNewer,
                            String filterGraphFlag,
                            Map<String, Boolean> encoders,
                            Model model,
                            List<MissingItem> missing,
                            String checkedAt) {

    public record Tool(String name, boolean available, String path, String version, Integer majorVersion) {
    }

    public record Model(String path, boolean present, long sizeBytes) {
    }

    public record MissingItem(String item, String fix) {
    }
}
