import { createTheme } from '@mui/material/styles';

const theme = createTheme({
    palette: {
        mode: 'light',
        primary: {
            main: '#183153'
        },
        secondary: {
            main: '#F4B942'
        },
        background: {
            default: '#F5F7FA',
            paper: '#FFFFFF'
        }
    },
    typography: {
        fontFamily: '"Inter", "Segoe UI", Arial, sans-serif',
        button: {
            textTransform: 'none',
            fontWeight: 600
        }
    },
    shape: {
        borderRadius: 10
    }
});

export default theme;