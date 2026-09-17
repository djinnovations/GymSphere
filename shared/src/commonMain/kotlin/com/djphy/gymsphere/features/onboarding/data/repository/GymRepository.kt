package com.djphy.gymsphere.features.onboarding.data.repository

import com.djphy.gymsphere.core.network.supabase
import com.djphy.gymsphere.features.onboarding.data.model.GymDto
import com.djphy.gymsphere.features.onboarding.data.model.GymInsertDto
import com.djphy.gymsphere.features.onboarding.data.model.ProgramDto
import com.djphy.gymsphere.features.onboarding.data.model.ProgramInsertDto
import io.github.jan.supabase.postgrest.from

class GymRepository {

    suspend fun registerGym(gym: GymDto): GymDto {
        return supabase
            .from("gyms")
            .insert(
                GymInsertDto(
                    name = gym.name,
                    branch = gym.branch,
                    email = gym.email,
                    phone = gym.phone
                )
            ) {
                select()
            }
            .decodeSingle()
    }

    suspend fun savePrograms(programs: List<ProgramDto>) {
        val insertPrograms = programs.map {
            ProgramInsertDto(
                gym_id = it.gym_id!!,
                name = it.name,
                description = it.description,
                monthly_rate = it.monthly_rate,
                quarterly_rate = it.quarterly_rate,
                bi_annual_rate = it.bi_annual_rate,
                annual_rate = it.annual_rate
            )
        }

        supabase
            .from("programs")
            .insert(insertPrograms)
    }

    suspend fun getPrograms(gymId: String): List<ProgramDto> {
        return supabase
            .from("programs")
            .select {
                filter {
                    eq("gym_id", gymId)
                }
            }
            .decodeList()
    }

    suspend fun findGymByEmail(email: String): GymDto? {
        return supabase
            .from("gyms")
            .select {
                filter {
                    eq("email", email)
                }
                limit(1)
            }
            .decodeSingleOrNull()
    }

    suspend fun getGymDashboard(gymId: String): GymDto? {
        return supabase
            .from("gyms")
            .select {
                filter {
                    eq("id", gymId)
                }
                limit(1)
            }
            .decodeSingleOrNull()
    }

    suspend fun updateGym(gym: GymDto): GymDto {
        requireNotNull(gym.id) {
            "Gym ID is required to update gym profile"
        }

        return supabase
            .from("gyms")
            .update(
                GymInsertDto(
                    name = gym.name,
                    branch = gym.branch,
                    email = gym.email,
                    phone = gym.phone
                )
            ) {
                filter {
                    eq("id", gym.id)
                }
                select()
            }
            .decodeSingle()
    }

    suspend fun upsertPrograms(programs: List<ProgramDto>) {
        val upsertPrograms = programs.map {
            ProgramDto(
                id = it.id,
                gym_id = requireNotNull(it.gym_id),
                name = it.name,
                description = it.description,
                monthly_rate = it.monthly_rate,
                quarterly_rate = it.quarterly_rate,
                bi_annual_rate = it.bi_annual_rate,
                annual_rate = it.annual_rate
            )
        }

        supabase
            .from("programs")
            .upsert(
                upsertPrograms
            )
    }

    suspend fun deleteProgram(programId: String) {
        supabase
            .from("programs")
            .delete {
                filter {
                    eq("id", programId)
                }
            }
    }
}
