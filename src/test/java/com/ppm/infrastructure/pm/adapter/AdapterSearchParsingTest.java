package com.ppm.infrastructure.pm.adapter;

import com.ppm.domain.model.SearchHit;
import com.ppm.infrastructure.process.ProcessExecutor;
import com.ppm.infrastructure.process.ProcessResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

/** Search-output parsing tests, again driven by a mocked {@link ProcessExecutor}. */
@ExtendWith(MockitoExtension.class)
class AdapterSearchParsingTest {

    @Mock
    ProcessExecutor executor;

    private void stubStdout(String... lines) {
        when(executor.execute(anyList())).thenReturn(new ProcessResult(0, List.of(lines), ""));
    }

    @Test
    void homebrewSearchSkipsSectionHeaders() {
        stubStdout("==> Formulae", "git", "git-lfs", "==> Casks", "github");
        List<SearchHit> hits = new HomebrewAdapter(executor).search("git");

        assertEquals(3, hits.size());
        assertEquals("git", hits.get(0).name().value());
        assertEquals("github", hits.get(2).name().value());
    }

    @Test
    void aptSearchParsesNameAndDescription() {
        stubStdout(
                "Sorting...",
                "Full Text Search...",
                "git/now 1:2.39.2 arm64 [installed]",
                "  fast, scalable, distributed revision control system");
        List<SearchHit> hits = new AptAdapter(executor).search("git");

        assertEquals(1, hits.size());
        assertEquals("git", hits.get(0).name().value());
        assertEquals("fast, scalable, distributed revision control system",
                hits.get(0).description());
    }

    @Test
    void dnfSearchParsesNameArchAndDescription() {
        stubStdout(
                "====== Name Exactly Matched: git ======",
                "git.x86_64 : Fast Version Control System");
        List<SearchHit> hits = new DnfAdapter(executor).search("git");

        assertEquals(1, hits.size());
        assertEquals("git", hits.get(0).name().value());
        assertEquals("Fast Version Control System", hits.get(0).description());
    }

    @Test
    void pacmanSearchParsesRepoSlashName() {
        stubStdout(
                "extra/git 2.43.0-1 (base-devel)",
                "    the fast distributed version control system");
        List<SearchHit> hits = new PacmanAdapter(executor).search("git");

        assertEquals(1, hits.size());
        assertEquals("git", hits.get(0).name().value());
    }

    @Test
    void flatpakSearchUsesApplicationId() {
        stubStdout("GNU Image Manipulation\tCreate images\torg.gimp.GIMP\t2.10.38\tstable\tflathub");
        List<SearchHit> hits = new FlatpakAdapter(executor).search("gimp");

        assertEquals(1, hits.size());
        assertEquals("org.gimp.GIMP", hits.get(0).name().value());
        assertEquals("Create images", hits.get(0).description());
    }

    @Test
    void snapFindParsesNameAndSummary() {
        stubStdout(
                "Name    Version  Publisher  Notes  Summary",
                "hello   2.10     canonical  -      GNU Hello prints a greeting");
        List<SearchHit> hits = new SnapAdapter(executor).search("hello");

        assertEquals(1, hits.size());
        assertEquals("hello", hits.get(0).name().value());
        assertEquals("GNU Hello prints a greeting", hits.get(0).description());
    }

    @Test
    void wingetSearchReusesColumnParsing() {
        stubStdout(
                "Name            Id              Version   Source",
                "------------------------------------------------",
                "Git             Git.Git         2.43.0    winget");
        List<SearchHit> hits = new WingetAdapter(executor).search("git");

        assertEquals(1, hits.size());
        assertEquals("Git", hits.get(0).name().value());
    }
}
