package kr.java.thymeleaf.controller;


import kr.java.thymeleaf.model.entity.Memo;
import kr.java.thymeleaf.service.MemoService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/memo")
@RequiredArgsConstructor
public class MemoController {

    private final MemoService memoService;

    @GetMapping
    // org.springframework.ui.Model;
    public String list(Principal principal, Model model) {
        // principal.getName() = 로그인한 사용자의 username
        List<Memo> memos = memoService.getMyMemos(principal.getName());
        model.addAttribute("memos", memos);
        return "memo/list";
    }

    @GetMapping("/{id}")
    public String detail(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {

        Memo memo = memoService.getMemo(id);

        // UserDetails에서 username 가져오기
        String username = userDetails.getUsername();
        boolean isOwner = memo.getAuthor().getUsername().equals(username);

        model.addAttribute("memo", memo);
        model.addAttribute("isOwner", isOwner);
        return "memo/detail";
    }

    @GetMapping("/new")
    // import org.springframework.security.core.Authentication;
    public String createForm(Authentication authentication, Model model) {
        // 현재 사용자의 권한 목록 확인
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

        model.addAttribute("isAdmin", isAdmin);
        return "memo/form";
    }

    @PostMapping("/new")
    public String create(
            @RequestParam String title,
            @RequestParam String content,
            Principal principal) {

        memoService.createMemo(title, content, principal.getName());
        return "redirect:/memo";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Principal principal, Model model) {
        Memo memo = memoService.getMemo(id);

        if (!memo.getAuthor().getUsername().equals(principal.getName())) {
            return "redirect:/memo";
        }

        model.addAttribute("memo", memo);
        return "memo/edit";
    }

    private String getAuthorName(Long memoId) {
        return memoService.getMemo(memoId).getAuthor().getUsername();
    }

    @PostMapping("/{id}/edit")
    public String update(
            @PathVariable Long id,
            @RequestParam String title,
            @RequestParam String content) {

        memoService.updateMemo(id, title, content, getAuthorName(id));
        return "redirect:/memo/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        memoService.deleteMemo(id, getAuthorName(id));
        return "redirect:/memo";
    }
}