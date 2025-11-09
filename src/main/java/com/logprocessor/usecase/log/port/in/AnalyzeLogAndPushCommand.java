package com.logprocessor.usecase.log.port.in;

import com.logprocessor.usecase.log.dto.AnalyzeLogAndPushCommandInput;
import com.logprocessor.usecase.log.dto.AnalyzeLogAndPushCommandOutput;

import java.io.IOException;

public interface AnalyzeLogAndPushCommand {

    public AnalyzeLogAndPushCommandOutput execute(AnalyzeLogAndPushCommandInput input) throws IOException;

}
