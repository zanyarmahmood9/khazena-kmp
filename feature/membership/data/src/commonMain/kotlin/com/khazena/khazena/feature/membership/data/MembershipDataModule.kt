package com.khazena.khazena.feature.membership.data

import com.khazena.khazena.feature.membership.domain.MembershipRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val membershipDataModule = module {
    singleOf(::FakeMembershipRepository) bind MembershipRepository::class
}
