package com.khazena.khazena.feature.business.scan.data

import com.khazena.khazena.core.data.demo.InMemoryDemoDataSettings
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.domain.demo.DemoDataMode
import com.khazena.khazena.feature.business.scan.domain.CodeCheck
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.test.runTest

class FakeScanMemberRepositoryTest {

    private val demo = InMemoryDemoDataSettings()
    private val repository = FakeScanMemberRepository(demo)

    private suspend fun check(code: String) = (repository.check(code) as Result.Success).data

    @Test
    fun liveScanMeCodeVerifies() = runTest {
        val verified = assertIs<CodeCheck.Verified>(check("4821 · 0937 · 7Q"))
        assertEquals(verified.member, repository.member(verified.member.id))
    }

    @Test
    fun otherCodesAreExpiredOrNotOurs() = runTest {
        assertEquals(CodeCheck.CodeExpired, check("23456789AB"))
        assertEquals(CodeCheck.NotRecognised, check("https://example.com/menu"))
        assertEquals(CodeCheck.NotRecognised, check("5901234123457"))
    }

    @Test
    fun emptyModeMeansExpiredMembership() = runTest {
        demo.setMode(DemoDataMode.Empty)
        assertIs<CodeCheck.MembershipExpired>(check("4821 0937 7Q"))
    }

    @Test
    fun receiptsNumberFrom0417() = runTest {
        val member = assertIs<CodeCheck.Verified>(check("482109377Q")).member
        val receipt = (repository.createReceipt(member.id, emptyList(), 30_000) as Result.Success).data
        assertEquals("0417", receipt.number.takeLast(4))
        assertEquals(21_000, receipt.totalIqd)
    }
}
