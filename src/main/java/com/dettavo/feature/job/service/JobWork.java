package com.dettavo.feature.job.service;

import com.dettavo.feature.job.dto.request.JobContext;

/** The work a job performs. */
@FunctionalInterface
public interface JobWork {

    void run(JobContext context) throws Exception;
}
