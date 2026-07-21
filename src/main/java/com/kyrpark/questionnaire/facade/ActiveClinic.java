package com.kyrpark.questionnaire.facade;

import com.kyrpark.questionnaire.entity.Clinic;
import com.kyrpark.questionnaire.entity.Doctor;
import com.kyrpark.questionnaire.exception.ApiExceptions.BadRequestException;

/** Guards that a doctor has selected an active clinic before collecting data. */
final class ActiveClinic {

    private ActiveClinic() {
    }

    static Clinic require(Doctor doctor) {
        if (doctor.getClinic() == null) {
            throw new BadRequestException("Select an active clinic (POST /me/clinic) before collecting data");
        }
        return doctor.getClinic();
    }
}
