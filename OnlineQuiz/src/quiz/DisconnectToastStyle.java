package quiz;

public final class DisconnectToastStyle {

    private DisconnectToastStyle() {
    }

    public static String getCss() {
        return """
.disconnect-toast {
    position: fixed;
    top: 18px;
    left: 50%;
    width: calc(100% - 30px);
    max-width: 450px;
    display: flex;
    align-items: center;
    gap: 14px;
    padding: 16px 19px;
    background: rgba(30,41,59,0.97);
    border: 1px solid #22c55e;
    border-left: 5px solid #22c55e;
    border-radius: 14px;
    box-shadow: 0 15px 40px rgba(0,0,0,0.4);
    backdrop-filter: blur(15px);
    z-index: 10000;
    opacity: 0;
    visibility: hidden;
    pointer-events: none;
}

.disconnect-toast.show {
    visibility: visible;
    pointer-events: none;
    animation: toastEnter 0.4s cubic-bezier(0.2,0.8,0.2,1) forwards;
}

.disconnect-toast.hide {
    visibility: visible;
    animation: toastOutro 0.35s ease forwards;
}

.disconnect-toast-icon {
    width: 40px;
    height: 40px;
    flex-shrink: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 50%;
    background: rgba(34,197,94,0.15);
    color: #4ade80;
    font-size: 20px;
    font-weight: bold;
}

.disconnect-toast-title {
    color: #4ade80;
    font-size: 15px;
    font-weight: bold;
    margin-bottom: 5px;
}

.disconnect-toast-message {
    color: #cbd5e1;
    font-size: 13px;
    line-height: 1.6;
}

.disconnect-toast.connection-lost {
    border-color: #ef4444;
    border-left-color: #ef4444;
}

.disconnect-toast.connection-lost .disconnect-toast-icon {
    background: rgba(248,113,113,0.15);
    color: #f87171;
}

.disconnect-toast.connection-lost .disconnect-toast-title {
    color: #f87171;
}

.disconnect-toast.connection-restored {
    border-color: #22c55e;
    border-left-color: #22c55e;
}

.disconnect-toast.connection-restored .disconnect-toast-icon {
    background: rgba(34,197,94,0.15);
    color: #4ade80;
}

.disconnect-toast.connection-restored .disconnect-toast-title {
    color: #4ade80;
}

@keyframes toastEnter {
    0% {
        opacity: 0;
        transform: translate(-50%, -35px) scale(0.96);
    }
    70% {
        opacity: 1;
        transform: translate(-50%, 4px) scale(1.01);
    }
    100% {
        opacity: 1;
        transform: translate(-50%, 0) scale(1);
    }
}

@keyframes toastOutro {
    from {
        opacity: 1;
        transform: translate(-50%, 0) scale(1);
    }
    to {
        opacity: 0;
        transform: translate(-50%, -25px) scale(0.96);
    }
}

@media (prefers-reduced-motion: reduce) {
    .disconnect-toast.show,
    .disconnect-toast.hide {
        animation-duration: 0.01ms !important;
    }
}
""";
    }
}
