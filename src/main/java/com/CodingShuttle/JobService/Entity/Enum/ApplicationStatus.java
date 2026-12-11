package com.CodingShuttle.JobService.Entity.Enum;

import java.util.EnumSet;
import java.util.Set;

public enum ApplicationStatus {
    APPLIED,
    UNDER_REVIEW,
    SHORTLISTED,
    INTERVIEW,
    OFFERED,
    REJECTED,
    WITHDRAWN;

    private static final Set<ApplicationStatus> TERMINAL = EnumSet.of(REJECTED, WITHDRAWN);

    private static final Set<ApplicationStatus> RECRUITER_ASSIGNABLE = EnumSet.of(OFFERED, UNDER_REVIEW, SHORTLISTED, INTERVIEW, REJECTED);


    public boolean isTerminal() {
        return TERMINAL.contains(this);
    }

    public boolean isRecruiterAssignable() {
        return RECRUITER_ASSIGNABLE.contains(this);
    }
}
