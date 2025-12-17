package kr.java.thymeleaf.service;

import kr.java.thymeleaf.model.entity.Memo;
import kr.java.thymeleaf.model.entity.UserAccount;
import kr.java.thymeleaf.model.repository.MemoRepository;
import kr.java.thymeleaf.model.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
// org.springframework.transaction.annotation.Transactional;
@Transactional(readOnly = true)
public class MemoService {

    private final MemoRepository memoRepository;
    private final UserAccountRepository userAccountRepository;

    public List<Memo> getMyMemos(String username) {
        UserAccount user = userAccountRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        return memoRepository.findByAuthorIdWithAuthor(user.getId());
    }

    public Memo getMemo(Long id) {
        return memoRepository.findByIdWithAuthor(id)
                .orElseThrow(() -> new IllegalArgumentException("메모를 찾을 수 없습니다."));
    }

    @Transactional
    public Memo createMemo(String title, String content, String username) {
        UserAccount author = userAccountRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        Memo memo = new Memo();
        memo.setTitle(title);
        memo.setContent(content);
        memo.setAuthor(author);

        return memoRepository.save(memo);
    }

    @Transactional
    @PreAuthorize("#username == authentication.name")
    public void updateMemo(
            Long id, String title, String content, String username) {
        Memo memo = getMemo(id);
        memo.setTitle(title);
        memo.setContent(content);
    }

    @Transactional
    @PreAuthorize("#username == principal.username or hasRole('ADMIN')")
    public void deleteMemo(Long id, String username) {
        Memo memo = getMemo(id);
        memoRepository.delete(memo);
    }
}