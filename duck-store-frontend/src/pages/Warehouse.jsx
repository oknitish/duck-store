import { useEffect, useState } from 'react';
import {
    Alert, Box, Container, Paper, Typography,
    CircularProgress, Stack, Button, Snackbar
} from '@mui/material';

import InventoryIcon from '@mui/icons-material/Inventory2';
import WidgetsIcon from '@mui/icons-material/Widgets';
import AddIcon from '@mui/icons-material/Add';

import DuckTable from '../components/DuckTable';
import DuckFormDialog from '../components/DuckFormDialog';
import DeleteConfirmDialog from '../components/DeleteConfirmDialog';

import { getAllDucks, addDuck, updateDuck, deleteDuck } from '../api/duckApi';

export default function Warehouse() {
    const [ducks, setDucks] = useState([]);
    const [direction, setDirection] = useState('desc');
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [success, setSuccess] = useState('');
    const [dialogOpen, setDialogOpen] = useState(false);
    const [selectedDuck, setSelectedDuck] = useState(null);
    const [duckToDelete, setDuckToDelete] = useState(null);
    const [refreshKey, setRefreshKey] = useState(0);

    useEffect(() => {
        const controller = new AbortController();

        const fetchDucks = async () => {
            setLoading(true);
            setError('');

            try {
                const response = await getAllDucks(direction, controller.signal);

                if (!controller.signal.aborted) {
                    setDucks(response.data);
                }
            } catch (err) {
                if (!controller.signal.aborted) {
                    console.error('Inventory API error:', err);
                    setError('Unable to load warehouse inventory.');
                }
            } finally {
                if (!controller.signal.aborted) {
                    setLoading(false);
                }
            }
        };

        fetchDucks();

        return () => controller.abort();
    }, [direction, refreshKey]);

    const refreshInventory = () => {
        setRefreshKey((previous) => previous + 1);
    };

    const handleSort = () => {
        setDirection((previous) => previous === 'asc' ? 'desc' : 'asc');
    };

    const handleAddClick = () => {
        setSelectedDuck(null);
        setDialogOpen(true);
    };

    const handleEditClick = (duck) => {
        setSelectedDuck(duck);
        setDialogOpen(true);
    };

    const handleClose = () => {
        setDialogOpen(false);
        setSelectedDuck(null);
    };

    const handleSaveDuck = async (data) => {
        if (selectedDuck) {
            await updateDuck(selectedDuck.id, data);
            setSuccess('Duck updated successfully.');
        } else {
            await addDuck(data);
            setSuccess('Duck added successfully.');
        }

        refreshInventory();
    };

    const handleDeleteClick = (duck) => {
        setDuckToDelete(duck);
    };

    const handleDeleteDuck = async (id) => {
        await deleteDuck(id);
        setSuccess('Duck deleted successfully.');
        refreshInventory();
    };

    const totalQuantity = ducks.reduce((total, duck) => total + duck.quantity, 0);

    return (
        <Container maxWidth="xl" sx={{ py: 4 }}>

            <Box sx={{
                display: 'flex',
                flexDirection: { xs: 'column', sm: 'row' },
                justifyContent: 'space-between',
                alignItems: { xs: 'stretch', sm: 'center' },
                gap: 2
            }}>
                <Typography variant="h4" fontWeight={700} color="primary.main">
                    Warehouse Inventory
                </Typography>

                <Button variant="contained" startIcon={<AddIcon />}
                    onClick={handleAddClick}>
                    Add Duck
                </Button>
            </Box>

            <Typography color="text.secondary" sx={{ mt: 1, mb: 4 }}>
                Manage duck stock, pricing and inventory availability.
            </Typography>

            <Stack direction={{ xs: 'column', sm: 'row' }}
                spacing={3} sx={{ mb: 4 }}>

                <Paper variant="outlined" sx={{ flex: 1, p: 3 }}>
                    <InventoryIcon color="primary" />
                    <Typography color="text.secondary">Active Products</Typography>

                    <Typography variant="h4" fontWeight={700}>
                        {loading || error ? '—' : ducks.length}
                    </Typography>
                </Paper>

                <Paper variant="outlined" sx={{ flex: 1, p: 3 }}>
                    <WidgetsIcon color="primary" />
                    <Typography color="text.secondary">Total Stock</Typography>

                    <Typography variant="h4" fontWeight={700}>
                        {loading || error ? '—' : totalQuantity.toLocaleString('en-US')}
                    </Typography>
                </Paper>
            </Stack>

            {error && (
                <Alert severity="error" sx={{ mb: 3 }}
                    action={<Button color="inherit" size="small" onClick={refreshInventory}>Retry</Button>}>
                    {error}
                </Alert>
            )}

            {loading ? (
                <Box sx={{ display: 'flex', justifyContent: 'center', py: 6 }}>
                    <CircularProgress />
                </Box>
            ) : !error && (
                <DuckTable
                    ducks={ducks}
                    direction={direction}
                    onSort={handleSort}
                    onEdit={handleEditClick}
                    onDelete={handleDeleteClick}
                />
            )}

            {dialogOpen && (
                <DuckFormDialog
                    duck={selectedDuck}
                    onClose={handleClose}
                    onSave={handleSaveDuck}
                />
            )}

            {duckToDelete && (
                <DeleteConfirmDialog
                    duck={duckToDelete}
                    onClose={() => setDuckToDelete(null)}
                    onConfirm={handleDeleteDuck}
                />
            )}

            <Snackbar
                open={Boolean(success)}
                autoHideDuration={4000}
                onClose={() => setSuccess('')}
                anchorOrigin={{ vertical: 'bottom', horizontal: 'right' }}>

                <Alert severity="success" variant="filled"
                    onClose={() => setSuccess('')}>
                    {success}
                </Alert>
            </Snackbar>

        </Container>
    );
}