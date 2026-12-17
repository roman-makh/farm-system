package com.farm.controller;
import com.farm.service.RecordNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
/**
 * Добавляет признаки доступа в HTML-модель и преобразует ошибки данных в русскоязычные ответы без SQL.
 */
@ControllerAdvice
public class PageAdvice {
    /** Создаёт объект с исходными значениями полей. */
    public PageAdvice() {}

    /**
     * Добавляет в модель имя текущего пользователя и признак роли ADMIN.
     * @param model модель HTML-страницы
     * @param auth текущая аутентификация
     */
    @ModelAttribute void identity(Model model, Authentication auth) {
        model.addAttribute("isAdmin", auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }
    /**
     * Отображает сообщение нарушения бизнес-правила.
     * @param ex обрабатываемое исключение
     * @param model модель HTML-страницы
     * @return имя HTML-шаблона или адрес перенаправления
     */
    @ExceptionHandler(com.farm.service.BusinessRuleException.class) @ResponseStatus(HttpStatus.CONFLICT)
    String business(com.farm.service.BusinessRuleException ex, Model model) { model.addAttribute("message", ex.getMessage()); return "record-error"; }
    /**
     * Отображает сообщение о нарушении целостности связанных данных.
     * @param model модель HTML-страницы
     * @return имя HTML-шаблона или адрес перенаправления
     */
    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class) @ResponseStatus(HttpStatus.CONFLICT)
    String integrity(Model model) { model.addAttribute("message", "Операция невозможна: запись связана с другими данными или выбранная связанная запись уже удалена. Обновите страницу."); return "record-error"; }
    /**
     * Предлагает повторить операцию при конфликте блокировок.
     * @param model модель HTML-страницы
     * @return имя HTML-шаблона или адрес перенаправления
     */
    @ExceptionHandler(org.springframework.dao.PessimisticLockingFailureException.class) @ResponseStatus(HttpStatus.CONFLICT)
    String lockConflict(Model model) { model.addAttribute("message", "Данные сейчас изменяются другим запросом. Повторите действие."); return "record-error"; }
    /**
     * Отображает сообщение об отсутствии запрошенной записи.
     * @param model модель HTML-страницы
     * @return имя HTML-шаблона или адрес перенаправления
     */
    @ExceptionHandler(RecordNotFoundException.class) @ResponseStatus(HttpStatus.NOT_FOUND)
    String missing(Model model) { model.addAttribute("message", "Запись не найдена. Возможно, она уже удалена."); return "record-error"; }
    /**
     * Отображает сообщение о некорректном адресе или параметрах запроса.
     * @param model модель HTML-страницы
     * @return имя HTML-шаблона или адрес перенаправления
     */
    @ExceptionHandler(org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    String badRequest(Model model) { model.addAttribute("message", "Некорректный адрес или параметры запроса."); return "record-error"; }
}
