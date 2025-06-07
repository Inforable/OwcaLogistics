package com.owca.logistics.plugin.types.reportgenerator;

import com.owca.logistics.service.ServiceFacade;
import java.io.File;

public interface ReportStrategy {
    void generate(ServiceFacade serviceFacade, File outputFile, String... params);
}