package com.devlog.auto_retro.aigeneration.application.port.in;


public record TagCreateCommand(
                               String title,
                               String workContent,
                               String problemContent,
                               String solutionContent,
                               String learnedContent) {
}
