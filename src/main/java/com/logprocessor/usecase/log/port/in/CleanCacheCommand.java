package com.logprocessor.usecase.log.port.in;

import com.logprocessor.usecase.log.dto.CleanCacheCommandInput;
import com.logprocessor.usecase.log.dto.CleanCacheCommandOutput;

public interface CleanCacheCommand {
    
    CleanCacheCommandOutput execute(CleanCacheCommandInput input);
}
